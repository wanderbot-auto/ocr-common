package io.github.subhamtyagi.ocr.flow;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.github.subhamtyagi.ocr.R;
import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.model.ModelDataManager;
import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.ocr.OcrEngine;
import io.github.subhamtyagi.ocr.realtime.LiveOcrSnapshot;
import io.github.subhamtyagi.ocr.realtime.LiveOcrUseCase;
import io.github.subhamtyagi.ocr.settings.OcrSettings;
import io.github.subhamtyagi.ocr.settings.OcrSettingsManager;
import io.github.subhamtyagi.ocr.utils.Language;
import io.github.subhamtyagi.ocr.utils.Utils;

public class LiveOcrViewModel extends AndroidViewModel {

    private final MutableLiveData<LiveOcrState> viewState = new MutableLiveData<>(LiveOcrState.builder().build());
    private final MutableLiveData<UiEvent<LiveOcrEffect>> effects = new MutableLiveData<>();
    private final OcrSettingsManager settingsManager;
    private final ModelDataManager modelManager;
    private final OcrEngine ocrEngine;
    private final LiveOcrUseCase liveOcrUseCase;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private OcrSettings currentSettings;
    private volatile LiveOcrState latestState = LiveOcrState.builder().build();

    public LiveOcrViewModel(@NonNull Application application,
                            OcrSettingsManager settingsManager,
                            ModelDataManager modelManager,
                            OcrEngine ocrEngine,
                            ImagePipeline imagePipeline) {
        super(application);
        this.settingsManager = settingsManager;
        this.modelManager = modelManager;
        this.ocrEngine = ocrEngine;
        this.liveOcrUseCase = new LiveOcrUseCase(imagePipeline, ocrEngine);
    }

    public LiveData<LiveOcrState> getViewState() {
        return viewState;
    }

    public LiveData<UiEvent<LiveOcrEffect>> getEffects() {
        return effects;
    }

    public void start(boolean hasCameraPermission) {
        currentSettings = settingsManager.load(getApplication());
        liveOcrUseCase.updateSettings(currentSettings);
        emitState(latestState.buildUpon()
                .setLanguageLabel(settingsManager.getSelectedLanguagesLabel(currentSettings))
                .setPaused(!currentSettings.shouldAutoStartLiveOcr())
                .setAutoStartEnabledByDefault(currentSettings.shouldAutoStartLiveOcr())
                .setOverlayVisible(currentSettings.isLiveOverlayVisibleByDefault())
                .setPermissionRequired(!hasCameraPermission)
                .setStatusMessage(getApplication().getString(hasCameraPermission
                        ? R.string.live_ocr_initializing
                        : R.string.live_ocr_permission_required))
                .build());
        ensureOcrReady();
        if (!hasCameraPermission) {
            effects.postValue(new UiEvent<>(new LiveOcrEffect.RequestCameraPermission()));
        }
    }

    public void onCameraPermissionResult(boolean granted) {
        emitState(latestState.buildUpon()
                .setPermissionRequired(!granted)
                .setStatusMessage(getApplication().getString(granted
                        ? (latestState.isOcrReady()
                                ? (latestState.isPaused() ? R.string.live_ocr_paused : R.string.live_ocr_ready)
                                : R.string.live_ocr_initializing)
                        : R.string.live_ocr_permission_required))
                .build());
        if (!granted) {
            effects.postValue(new UiEvent<>(new LiveOcrEffect.ShowMessage(getApplication().getString(R.string.live_ocr_permission_denied))));
        }
    }

    public void onPauseToggled() {
        boolean paused = !latestState.isPaused();
        emitState(latestState.buildUpon()
                .setPaused(paused)
                .setAnalyzing(false)
                .setStatusMessage(getApplication().getString(paused ? R.string.live_ocr_paused : R.string.live_ocr_ready))
                .build());
    }

    public void onOverlayToggled() {
        emitState(latestState.buildUpon().setOverlayVisible(!latestState.isOverlayVisible()).build());
    }

    public void onDownloadConfirmed(Set<Language> missingLanguages) {
        executorService.submit(() -> {
            boolean success = modelManager.downloadTrainingData(missingLanguages, new OcrModelManager.DownloadListener() {
                @Override
                public void onStart() {
                    emitState(latestState.buildUpon()
                            .setDownloadVisible(true)
                            .setDownloadProgress(0)
                            .setDownloadMessage(getApplication().getString(R.string.downloading_language))
                            .build());
                }

                @Override
                public void onProgress(int percentage, String size) {
                    emitState(latestState.buildUpon()
                            .setDownloadVisible(true)
                            .setDownloadProgress(percentage)
                            .setDownloadMessage(percentage + getApplication().getString(R.string.percentage_downloaded) + size + ".")
                            .build());
                }
            });
            emitState(latestState.buildUpon()
                    .setDownloadVisible(false)
                    .setDownloadProgress(0)
                    .setDownloadMessage("")
                    .build());
            if (success) {
                ensureOcrReady();
            } else {
                effects.postValue(new UiEvent<>(new LiveOcrEffect.ShowMessage(getApplication().getString(R.string.live_ocr_download_failed))));
            }
        });
    }

    public void onFrameAnalysisStarted() {
        emitState(latestState.buildUpon().setAnalyzing(true).build());
    }

    public void onFrameAnalysisCompleted(LiveOcrSnapshot snapshot) {
        int regionCount = snapshot.getOverlayItems().size();
        emitState(latestState.buildUpon()
                .setAnalyzing(false)
                .setSourceWidth(snapshot.getSourceWidth())
                .setSourceHeight(snapshot.getSourceHeight())
                .setOverlayItems(snapshot.getOverlayItems())
                .setStatusMessage(getApplication().getResources().getQuantityString(
                        R.plurals.live_ocr_detected_text, regionCount, regionCount))
                .build());
    }

    public void onFrameAnalysisFailed(Throwable throwable) {
        emitState(latestState.buildUpon().setAnalyzing(false).build());
        effects.postValue(new UiEvent<>(new LiveOcrEffect.ShowMessage(getApplication().getString(R.string.live_ocr_analysis_failed))));
    }

    public void onCameraStarted() {
        emitState(latestState.buildUpon()
                .setStatusMessage(getApplication().getString(latestState.isPaused() ? R.string.live_ocr_paused : R.string.live_ocr_ready))
                .build());
    }

    public void onCameraError(Throwable throwable) {
        effects.postValue(new UiEvent<>(new LiveOcrEffect.ShowMessage(getApplication().getString(R.string.live_ocr_camera_unavailable))));
    }

    public boolean canAnalyzeFrames() {
        LiveOcrState state = latestState;
        return state.canStartCamera() && !state.isPaused();
    }

    public LiveOcrUseCase getLiveOcrUseCase() {
        return liveOcrUseCase;
    }

    public long getFrameIntervalMs() {
        return liveOcrUseCase.getFrameIntervalMs();
    }

    @Override
    protected void onCleared() {
        executorService.shutdownNow();
        ocrEngine.shutdown();
    }

    private void ensureOcrReady() {
        Set<Language> missingLanguages = modelManager.getMissingLanguages(currentSettings);
        if (missingLanguages.isEmpty()) {
            initializeOcr();
            return;
        }
        if (!Utils.isNetworkAvailable(getApplication())) {
            effects.postValue(new UiEvent<>(new LiveOcrEffect.ShowMessage(getApplication().getString(R.string.you_are_not_connected_to_internet))));
            emitState(latestState.buildUpon().setStatusMessage(getApplication().getString(R.string.live_ocr_model_missing)).build());
            return;
        }
        if (currentSettings.isWifiOnlyAutoDownloadEnabled() && Utils.isWifiConnected(getApplication())) {
            if (!latestState.isDownloadVisible()) {
                onDownloadConfirmed(missingLanguages);
            }
            emitState(latestState.buildUpon().setStatusMessage(getApplication().getString(R.string.live_ocr_model_missing)).build());
            return;
        }
        effects.postValue(new UiEvent<>(new LiveOcrEffect.ShowDownloadPrompt(
                missingLanguages,
                getApplication().getString(R.string.download_description, modelManager.getMissingLanguageNames(missingLanguages))
        )));
        emitState(latestState.buildUpon().setStatusMessage(getApplication().getString(R.string.live_ocr_model_missing)).build());
    }

    private void initializeOcr() {
        executorService.submit(() -> {
            try {
                ocrEngine.initialize(currentSettings);
                emitState(latestState.buildUpon()
                        .setOcrReady(true)
                        .setStatusMessage(getApplication().getString(latestState.isPermissionRequired()
                                ? R.string.live_ocr_permission_required
                                : (latestState.isPaused() ? R.string.live_ocr_paused : R.string.live_ocr_ready)))
                        .build());
            } catch (Exception e) {
                emitState(latestState.buildUpon().setOcrReady(false).build());
                effects.postValue(new UiEvent<>(new LiveOcrEffect.ShowMessage(getApplication().getString(R.string.live_ocr_init_failed))));
            }
        });
    }

    private void emitState(LiveOcrState state) {
        latestState = state;
        viewState.postValue(state);
    }
}
