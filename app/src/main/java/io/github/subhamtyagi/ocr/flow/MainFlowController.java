package io.github.subhamtyagi.ocr.flow;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import com.googlecode.tesseract.android.TessBaseAPI;

import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.utils.Language;

public class MainFlowController implements TessBaseAPI.ProgressNotifier {

    public interface View {
        void render(MainViewState state);

        void requestImageSelection();

        void showDownloadPrompt(Set<Language> missingLanguages, String message);

        void showMessage(String message);

        void showOcrResult(String text);
    }

    private final View view;
    private final MainFlowUseCase useCase;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private MainViewState viewState = MainViewState.builder().build();
    private boolean isRefresh;

    public MainFlowController(View view, MainFlowUseCase useCase) {
        this.view = view;
        this.useCase = useCase;
    }

    public void start() {
        reloadSettings();
    }

    public void reloadSettings() {
        emitState(useCase.refreshSettings(viewState));
        Bitmap persistedImage = useCase.loadPersistedImageIfEnabled();
        if (persistedImage != null) {
            emitState(useCase.withDisplayedImage(viewState, persistedImage));
        }
        initializeOcrIfModelReady();
    }

    public String getLastText() {
        return useCase.getLastText();
    }

    public void onScanRequested() {
        MainFlowUseCase.ModelReadiness readiness = ensureModelReady();
        if (!readiness.isReady()) {
            return;
        }
        if (useCase.isOcrReady()) {
            handler.post(view::requestImageSelection);
        } else {
            initializeOcrIfModelReady();
        }
    }

    public void onRetryRequested(@Nullable Bitmap bitmap) {
        if (bitmap == null) {
            return;
        }
        MainFlowUseCase.ModelReadiness readiness = ensureModelReady();
        if (!readiness.isReady()) {
            return;
        }
        if (!useCase.isOcrReady()) {
            initializeOcrIfModelReady();
            return;
        }
        isRefresh = true;
        submitRecognition(bitmap);
    }

    public void onImageSelected(Uri imageUri) {
        MainFlowUseCase.ModelReadiness readiness = ensureModelReady();
        if (!readiness.isReady()) {
            return;
        }
        Bitmap bitmap = useCase.loadSelectedBitmap(imageUri);
        if (bitmap == null) {
            handler.post(() -> view.showMessage(useCase.getImageLoadFailedMessage()));
            return;
        }
        emitState(useCase.withDisplayedImage(viewState, bitmap));
        submitRecognition(bitmap);
    }

    public void onDownloadConfirmed(Set<Language> missingLanguages) {
        executorService.submit(() -> downloadTrainingData(missingLanguages));
    }

    public void destroy() {
        executorService.shutdownNow();
        useCase.destroy();
    }

    @Override
    public void onProgressValues(TessBaseAPI.ProgressValues progressValues) {
        int scaledProgress = (int) (progressValues.getPercent() * 1.46);
        emitState(useCase.buildRecognitionProgressState(viewState, scaledProgress));
    }

    private MainFlowUseCase.ModelReadiness ensureModelReady() {
        MainFlowUseCase.ModelReadiness readiness = useCase.ensureModelReady(viewState);
        emitState(readiness.getViewState());
        if (readiness.getBlockingMessage() != null) {
            handler.post(() -> view.showMessage(readiness.getBlockingMessage()));
        } else if (readiness.getPromptMessage() != null && readiness.getMissingLanguages() != null) {
            handler.post(() -> view.showDownloadPrompt(readiness.getMissingLanguages(), readiness.getPromptMessage()));
        }
        return readiness;
    }

    private void initializeOcrIfModelReady() {
        MainFlowUseCase.ModelReadiness readiness = ensureModelReady();
        if (!readiness.isReady()) {
            return;
        }
        executorService.submit(() -> {
            try {
                useCase.initializeOcr();
            } catch (Exception e) {
                handler.post(() -> view.showMessage(useCase.getOcrInitializationFailedMessage()));
            }
        });
    }

    private void downloadTrainingData(Set<Language> missingLanguages) {
        boolean success = useCase.downloadTrainingData(missingLanguages, new OcrModelManager.DownloadListener() {
            @Override
            public void onStart() {
                emitState(useCase.buildDownloadStartedState(viewState));
            }

            @Override
            public void onProgress(int percentage, String size) {
                emitState(useCase.buildDownloadProgressState(viewState, percentage, size));
            }
        });
        emitState(useCase.buildDownloadFinishedState(viewState));
        if (success) {
            initializeOcrIfModelReady();
        } else {
            handler.post(() -> view.showMessage(useCase.getDownloadFailedMessage()));
        }
    }

    private void submitRecognition(Bitmap bitmap) {
        executorService.submit(() -> recognize(bitmap));
    }

    private void recognize(Bitmap bitmap) {
        emitState(useCase.buildRecognitionStartedState(viewState));
        MainFlowUseCase.RecognitionOutcome outcome = useCase.recognize(bitmap, isRefresh, viewState);
        isRefresh = false;
        emitState(outcome.getViewState());
        handler.post(() -> {
            if (outcome.getResultText() != null) {
                view.showOcrResult(outcome.getResultText());
            }
            view.showMessage(outcome.getMessage());
        });
    }

    private void emitState(MainViewState newState) {
        viewState = newState;
        handler.post(() -> view.render(newState));
    }
}
