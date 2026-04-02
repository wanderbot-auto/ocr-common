package io.github.subhamtyagi.ocr.flow;

import android.graphics.Bitmap;
import android.net.Uri;

import com.googlecode.tesseract.android.TessBaseAPI;

import org.junit.Test;

import java.util.Collections;
import java.util.Set;

import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.model.ModelDataManager;
import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.ocr.OcrEngine;
import io.github.subhamtyagi.ocr.ocr.OcrInitializationException;
import io.github.subhamtyagi.ocr.ocr.OcrRecognitionResult;
import io.github.subhamtyagi.ocr.settings.OcrSettings;
import io.github.subhamtyagi.ocr.utils.Constants;
import io.github.subhamtyagi.ocr.utils.Language;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MainFlowUseCaseTest {

    @Test
    public void refreshSettings_updatesLanguageLabel() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(Constants.PREPROCESSING_LEVEL_STANDARD, false, true);
        runtime.languageLabel = "English, German";
        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), new FakeModelManager(), new FakeOcrEngine());

        MainViewState state = useCase.refreshSettings(MainViewState.builder().build());

        assertEquals("English, German", state.getLanguageLabel());
    }

    @Test
    public void ensureModelReady_returnsBlockedWhenNetworkUnavailable() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(Constants.PREPROCESSING_LEVEL_STANDARD, false, true);
        runtime.networkAvailable = false;
        runtime.noInternetMessage = "offline";

        FakeModelManager modelManager = new FakeModelManager();
        modelManager.missingLanguages = Collections.singleton(null);
        modelManager.missingLanguageNames = "English";

        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), modelManager, new FakeOcrEngine());

        MainFlowUseCase.ModelReadiness readiness = useCase.ensureModelReady(MainViewState.builder().build());

        assertFalse(readiness.isReady());
        assertFalse(readiness.shouldAutoDownload());
        assertNull(readiness.getMissingLanguages());
        assertNull(readiness.getPromptMessage());
        assertEquals("offline", readiness.getBlockingMessage());
    }

    @Test
    public void ensureModelReady_returnsPromptWhenDownloadIsRequired() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(Constants.PREPROCESSING_LEVEL_STANDARD, false, true);
        runtime.downloadPrompt = "download English";
        runtime.languageLabel = "English";

        FakeModelManager modelManager = new FakeModelManager();
        modelManager.missingLanguages = Collections.singleton(null);
        modelManager.missingLanguageNames = "English";

        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), modelManager, new FakeOcrEngine());

        MainFlowUseCase.ModelReadiness readiness = useCase.ensureModelReady(MainViewState.builder().build());

        assertFalse(readiness.isReady());
        assertFalse(readiness.shouldAutoDownload());
        assertNotNull(readiness.getMissingLanguages());
        assertEquals("download English", readiness.getPromptMessage());
        assertNull(readiness.getBlockingMessage());
        assertEquals("English", readiness.getViewState().getLanguageLabel());
    }

    @Test
    public void ensureModelReady_returnsAutoDownloadWhenWifiRuleMatches() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(Constants.PREPROCESSING_LEVEL_STANDARD, true, true);
        runtime.wifiConnected = true;

        FakeModelManager modelManager = new FakeModelManager();
        modelManager.missingLanguages = Collections.singleton(null);

        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), modelManager, new FakeOcrEngine());

        MainFlowUseCase.ModelReadiness readiness = useCase.ensureModelReady(MainViewState.builder().build());

        assertFalse(readiness.isReady());
        assertTrue(readiness.shouldAutoDownload());
        assertNotNull(readiness.getMissingLanguages());
        assertNull(readiness.getPromptMessage());
        assertNull(readiness.getBlockingMessage());
    }

    @Test
    public void recognize_usesConfiguredPreprocessingLevel() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(Constants.PREPROCESSING_LEVEL_STRONG, false, true);
        runtime.confidenceMessage = "With Confidence: 87%";

        FakeImagePipeline imagePipeline = new FakeImagePipeline();
        FakeOcrEngine ocrEngine = new FakeOcrEngine();
        ocrEngine.result = new OcrRecognitionResult("hello", 87, Collections.emptyList());

        MainFlowUseCase useCase = new MainFlowUseCase(runtime, imagePipeline, new FakeModelManager(), ocrEngine);
        useCase.refreshSettings(MainViewState.builder().build());

        MainFlowUseCase.RecognitionOutcome outcome = useCase.recognize(null, false, MainViewState.builder()
                .setRecognitionRunning(true)
                .setRecognitionProgress(42)
                .build());

        assertEquals(Constants.PREPROCESSING_LEVEL_STRONG, imagePipeline.lastPreprocessingLevel);
        assertEquals("hello", outcome.getResultText());
        assertEquals("With Confidence: 87%", outcome.getMessage());
        assertFalse(outcome.getViewState().isRecognitionRunning());
        assertEquals(0, outcome.getViewState().getRecognitionProgress());
    }

    @Test
    public void recognize_notReadyReturnsFailureMessageWithoutResult() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(Constants.PREPROCESSING_LEVEL_OFF, false, true);
        runtime.recognitionNotReadyMessage = "OCR is not ready yet";

        FakeOcrEngine ocrEngine = new FakeOcrEngine();
        ocrEngine.throwIllegalState = true;

        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), new FakeModelManager(), ocrEngine);
        useCase.refreshSettings(MainViewState.builder().build());

        MainFlowUseCase.RecognitionOutcome outcome = useCase.recognize(null, true, MainViewState.builder()
                .setRecognitionRunning(true)
                .setRecognitionProgress(99)
                .build());

        assertNull(outcome.getResultText());
        assertEquals("OCR is not ready yet", outcome.getMessage());
        assertFalse(outcome.getViewState().isRecognitionRunning());
        assertEquals(0, outcome.getViewState().getRecognitionProgress());
    }

    private static OcrSettings settings(int preprocessingLevel,
                                        boolean wifiOnlyAutoDownloadEnabled,
                                        boolean autoStartLiveOcr) {
        return new OcrSettings(
                Collections.<Language>emptySet(),
                preprocessingLevel,
                600L,
                true,
                wifiOnlyAutoDownloadEnabled,
                autoStartLiveOcr
        );
    }

    private static class FakeRuntime implements MainFlowRuntime {
        private OcrSettings settings;
        private String languageLabel = "";
        private boolean networkAvailable = true;
        private boolean wifiConnected;
        private String downloadPrompt = "prompt";
        private String noInternetMessage = "no internet";
        private String downloadingLanguageMessage = "downloading";
        private String downloadFailedMessage = "download failed";
        private String ocrInitializationFailedMessage = "ocr failed";
        private String imageLoadFailedMessage = "image failed";
        private String recognitionNotReadyMessage = "not ready";
        private String confidenceMessage = "confidence";

        @Override
        public OcrSettings loadSettings() {
            return settings;
        }

        @Override
        public String getLanguageLabel(OcrSettings settings) {
            return languageLabel;
        }

        @Override
        public boolean isNetworkAvailable() {
            return networkAvailable;
        }

        @Override
        public boolean isWifiConnected() {
            return wifiConnected;
        }

        @Override
        public String formatDownloadPrompt(String missingLanguageNames) {
            return downloadPrompt;
        }

        @Override
        public String getNoInternetMessage() {
            return noInternetMessage;
        }

        @Override
        public String getDownloadingLanguageMessage() {
            return downloadingLanguageMessage;
        }

        @Override
        public String formatDownloadProgress(int percentage, String size) {
            return percentage + ":" + size;
        }

        @Override
        public String getDownloadFailedMessage() {
            return downloadFailedMessage;
        }

        @Override
        public String getOcrInitializationFailedMessage() {
            return ocrInitializationFailedMessage;
        }

        @Override
        public String getImageLoadFailedMessage() {
            return imageLoadFailedMessage;
        }

        @Override
        public String getRecognitionNotReadyMessage() {
            return recognitionNotReadyMessage;
        }

        @Override
        public String getConfidenceMessage(int accuracy) {
            return confidenceMessage;
        }

        @Override
        public Bitmap loadBitmap(Uri imageUri) {
            return null;
        }
    }

    private static class FakeImagePipeline extends ImagePipeline {
        private int lastPreprocessingLevel = -1;

        @Override
        public Bitmap prepareForRecognition(Bitmap bitmap, int preprocessingLevel) {
            lastPreprocessingLevel = preprocessingLevel;
            return bitmap;
        }
    }

    private static class FakeModelManager implements ModelDataManager {
        private Set<Language> missingLanguages = Collections.emptySet();
        private String missingLanguageNames = "";
        private boolean downloadSucceeded = true;
        private Set<Language> lastDownloadLanguages;

        @Override
        public Set<Language> getMissingLanguages(OcrSettings settings) {
            return missingLanguages;
        }

        @Override
        public String getMissingLanguageNames(Set<Language> languages) {
            return missingLanguageNames;
        }

        @Override
        public boolean downloadTrainingData(Set<Language> languages, OcrModelManager.DownloadListener listener) {
            lastDownloadLanguages = languages;
            listener.onStart();
            listener.onProgress(50, "10 KB");
            return downloadSucceeded;
        }
    }

    private static class FakeOcrEngine implements OcrEngine {
        private boolean ready = true;
        private boolean throwIllegalState;
        private OcrRecognitionResult result = new OcrRecognitionResult("", 0, Collections.emptyList());
        private Bitmap lastBitmap;
        private TessBaseAPI.ProgressNotifier progressNotifier;

        @Override
        public boolean isReady() {
            return ready;
        }

        @Override
        public void initialize(OcrSettings settings) throws OcrInitializationException {
            ready = true;
        }

        @Override
        public OcrRecognitionResult recognize(Bitmap bitmap) {
            lastBitmap = bitmap;
            if (throwIllegalState) {
                throw new IllegalStateException("not ready");
            }
            return result;
        }

        @Override
        public void setProgressNotifier(TessBaseAPI.ProgressNotifier progressNotifier) {
            this.progressNotifier = progressNotifier;
        }

        @Override
        public void shutdown() {
        }
    }
}
