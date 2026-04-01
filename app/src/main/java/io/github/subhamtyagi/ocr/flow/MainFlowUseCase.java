package io.github.subhamtyagi.ocr.flow;

import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.Nullable;

import com.googlecode.tesseract.android.TessBaseAPI;

import java.util.Set;

import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.model.ModelDataManager;
import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.ocr.OcrInitializationException;
import io.github.subhamtyagi.ocr.ocr.OcrEngine;
import io.github.subhamtyagi.ocr.ocr.OcrRecognitionResult;
import io.github.subhamtyagi.ocr.settings.OcrSettings;
import io.github.subhamtyagi.ocr.utils.Language;

public class MainFlowUseCase {

    public static class ModelReadiness {
        private final MainViewState viewState;
        private final boolean ready;
        @Nullable
        private final Set<Language> missingLanguages;
        @Nullable
        private final String promptMessage;
        @Nullable
        private final String blockingMessage;

        private ModelReadiness(MainViewState viewState,
                               boolean ready,
                               @Nullable Set<Language> missingLanguages,
                               @Nullable String promptMessage,
                               @Nullable String blockingMessage) {
            this.viewState = viewState;
            this.ready = ready;
            this.missingLanguages = missingLanguages;
            this.promptMessage = promptMessage;
            this.blockingMessage = blockingMessage;
        }

        public static ModelReadiness ready(MainViewState viewState) {
            return new ModelReadiness(viewState, true, null, null, null);
        }

        public static ModelReadiness needsDownload(MainViewState viewState,
                                                   Set<Language> missingLanguages,
                                                   String promptMessage) {
            return new ModelReadiness(viewState, false, missingLanguages, promptMessage, null);
        }

        public static ModelReadiness blocked(MainViewState viewState, String blockingMessage) {
            return new ModelReadiness(viewState, false, null, null, blockingMessage);
        }

        public MainViewState getViewState() {
            return viewState;
        }

        public boolean isReady() {
            return ready;
        }

        @Nullable
        public Set<Language> getMissingLanguages() {
            return missingLanguages;
        }

        @Nullable
        public String getPromptMessage() {
            return promptMessage;
        }

        @Nullable
        public String getBlockingMessage() {
            return blockingMessage;
        }
    }

    public static class RecognitionOutcome {
        private final MainViewState viewState;
        @Nullable
        private final String resultText;
        private final String message;

        public RecognitionOutcome(MainViewState viewState, @Nullable String resultText, String message) {
            this.viewState = viewState;
            this.resultText = resultText;
            this.message = message;
        }

        public MainViewState getViewState() {
            return viewState;
        }

        @Nullable
        public String getResultText() {
            return resultText;
        }

        public String getMessage() {
            return message;
        }
    }

    private final MainFlowRuntime runtime;
    private final ImagePipeline imagePipeline;
    private final ModelDataManager modelManager;
    private final OcrEngine ocrService;

    private OcrSettings currentSettings;

    public MainFlowUseCase(MainFlowRuntime runtime,
                           ImagePipeline imagePipeline,
                           ModelDataManager modelManager,
                           OcrEngine ocrService) {
        this.runtime = runtime;
        this.imagePipeline = imagePipeline;
        this.modelManager = modelManager;
        this.ocrService = ocrService;
    }

    public void setProgressNotifier(TessBaseAPI.ProgressNotifier progressNotifier) {
        ocrService.setProgressNotifier(progressNotifier);
    }

    public MainViewState refreshSettings(MainViewState currentState) {
        currentSettings = runtime.loadSettings();
        return applySettings(currentState);
    }

    @Nullable
    public Bitmap loadPersistedImageIfEnabled() {
        if (currentSettings == null || !currentSettings.isPersistData()) {
            return null;
        }
        return runtime.loadPersistedImage();
    }

    public MainViewState withDisplayedImage(MainViewState currentState, Bitmap bitmap) {
        return currentState.buildUpon().setDisplayedImage(bitmap).build();
    }

    public ModelReadiness ensureModelReady(MainViewState currentState) {
        currentSettings = runtime.loadSettings();
        MainViewState updatedState = applySettings(currentState);
        Set<Language> missingLanguages = modelManager.getMissingLanguages(currentSettings);
        if (missingLanguages.isEmpty()) {
            return ModelReadiness.ready(updatedState);
        }
        if (!runtime.isNetworkAvailable()) {
            return ModelReadiness.blocked(updatedState, runtime.getNoInternetMessage());
        }
        return ModelReadiness.needsDownload(
                updatedState,
                missingLanguages,
                runtime.formatDownloadPrompt(modelManager.getMissingLanguageNames(missingLanguages))
        );
    }

    public boolean isOcrReady() {
        return ocrService.isReady();
    }

    public void initializeOcr() throws OcrInitializationException {
        if (currentSettings == null) {
            currentSettings = runtime.loadSettings();
        }
        ocrService.initialize(currentSettings);
    }

    @Nullable
    public Bitmap loadSelectedBitmap(Uri imageUri) {
        return runtime.loadBitmap(imageUri);
    }

    public MainViewState buildDownloadStartedState(MainViewState currentState) {
        return currentState.buildUpon()
                .setDownloadVisible(true)
                .setDownloadProgress(0)
                .setDownloadMessage(runtime.getDownloadingLanguageMessage())
                .build();
    }

    public MainViewState buildDownloadProgressState(MainViewState currentState, int percentage, String size) {
        return currentState.buildUpon()
                .setDownloadVisible(true)
                .setDownloadProgress(percentage)
                .setDownloadMessage(runtime.formatDownloadProgress(percentage, size))
                .build();
    }

    public MainViewState buildDownloadFinishedState(MainViewState currentState) {
        return currentState.buildUpon()
                .setDownloadVisible(false)
                .setDownloadProgress(0)
                .setDownloadMessage("")
                .build();
    }

    public boolean downloadTrainingData(Set<Language> missingLanguages, OcrModelManager.DownloadListener listener) {
        if (currentSettings == null) {
            currentSettings = runtime.loadSettings();
        }
        return modelManager.downloadTrainingData(currentSettings.getTrainingDataType(), missingLanguages, listener);
    }

    public MainViewState buildRecognitionStartedState(MainViewState currentState) {
        return currentState.buildUpon()
                .setRecognitionRunning(true)
                .setRecognitionProgress(0)
                .build();
    }

    public MainViewState buildRecognitionProgressState(MainViewState currentState, int scaledProgress) {
        return currentState.buildUpon().setRecognitionProgress(scaledProgress).build();
    }

    public RecognitionOutcome recognize(Bitmap bitmap, boolean isRefresh, MainViewState currentState) {
        OcrSettings settings = currentSettings != null ? currentSettings : runtime.loadSettings();
        Bitmap preparedBitmap = !isRefresh
                ? imagePipeline.prepareForRecognition(bitmap, settings.isPreprocessImage())
                : bitmap;
        runtime.savePersistedImage(preparedBitmap);

        try {
            OcrRecognitionResult result = ocrService.recognize(preparedBitmap);
            runtime.saveLastText(result.getText());
            Bitmap savedBitmap = runtime.loadPersistedImage();
            MainViewState nextState = currentState.buildUpon()
                    .setDisplayedImage(savedBitmap != null ? savedBitmap : preparedBitmap)
                    .setRecognitionRunning(false)
                    .setRecognitionProgress(0)
                    .build();
            return new RecognitionOutcome(nextState, result.getText(), runtime.getConfidenceMessage(result.getAccuracy()));
        } catch (IllegalStateException e) {
            MainViewState nextState = currentState.buildUpon()
                    .setRecognitionRunning(false)
                    .setRecognitionProgress(0)
                    .build();
            return new RecognitionOutcome(nextState, null, runtime.getRecognitionNotReadyMessage());
        }
    }

    public String getLastText() {
        return runtime.getLastText();
    }

    public String getOcrInitializationFailedMessage() {
        return runtime.getOcrInitializationFailedMessage();
    }

    public String getImageLoadFailedMessage() {
        return runtime.getImageLoadFailedMessage();
    }

    public String getDownloadFailedMessage() {
        return runtime.getDownloadFailedMessage();
    }

    public void destroy() {
        ocrService.shutdown();
    }

    private MainViewState applySettings(MainViewState currentState) {
        return currentState.buildUpon()
                .setLanguageLabel(runtime.getLanguageLabel(currentSettings))
                .setHistoryVisible(currentSettings.isPersistData())
                .build();
    }
}
