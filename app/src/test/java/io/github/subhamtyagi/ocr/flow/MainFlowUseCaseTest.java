package io.github.subhamtyagi.ocr.flow;

import android.graphics.Bitmap;
import android.net.Uri;

import com.googlecode.tesseract.android.TessBaseAPI;

import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.model.ModelDataManager;
import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.ocr.OcrEngine;
import io.github.subhamtyagi.ocr.ocr.OcrInitializationException;
import io.github.subhamtyagi.ocr.ocr.OcrRecognitionResult;
import io.github.subhamtyagi.ocr.settings.OcrSettings;
import io.github.subhamtyagi.ocr.utils.Language;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class MainFlowUseCaseTest {

    @Test
    public void refreshSettings_updatesLanguageLabelAndHistoryVisibility() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(true);
        runtime.languageLabel = "English, German";
        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), new FakeModelManager(), new FakeOcrEngine());

        MainViewState state = useCase.refreshSettings(MainViewState.builder().build());

        assertEquals("English, German", state.getLanguageLabel());
        assertTrue(state.isHistoryVisible());
    }

    @Test
    public void ensureModelReady_returnsBlockedWhenNetworkUnavailable() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(false);
        runtime.networkAvailable = false;
        runtime.noInternetMessage = "offline";

        FakeModelManager modelManager = new FakeModelManager();
        modelManager.missingLanguages = Collections.singleton(null);
        modelManager.missingLanguageNames = "English";

        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), modelManager, new FakeOcrEngine());

        MainFlowUseCase.ModelReadiness readiness = useCase.ensureModelReady(MainViewState.builder().build());

        assertFalse(readiness.isReady());
        assertNull(readiness.getMissingLanguages());
        assertNull(readiness.getPromptMessage());
        assertEquals("offline", readiness.getBlockingMessage());
        assertFalse(readiness.getViewState().isHistoryVisible());
    }

    @Test
    public void ensureModelReady_returnsPromptWhenDownloadIsRequired() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(true);
        runtime.networkAvailable = true;
        runtime.downloadPrompt = "download English";
        runtime.languageLabel = "English";

        FakeModelManager modelManager = new FakeModelManager();
        modelManager.missingLanguages = Collections.singleton(null);
        modelManager.missingLanguageNames = "English";

        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), modelManager, new FakeOcrEngine());

        MainFlowUseCase.ModelReadiness readiness = useCase.ensureModelReady(MainViewState.builder().build());

        assertFalse(readiness.isReady());
        assertNotNull(readiness.getMissingLanguages());
        assertEquals("download English", readiness.getPromptMessage());
        assertNull(readiness.getBlockingMessage());
        assertEquals("English", readiness.getViewState().getLanguageLabel());
        assertTrue(readiness.getViewState().isHistoryVisible());
    }

    @Test
    public void recognize_successStoresLastTextAndReturnsConfidenceMessage() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(true);
        runtime.confidenceMessage = "With Confidence: 87%";

        FakeOcrEngine ocrEngine = new FakeOcrEngine();
        ocrEngine.result = new OcrRecognitionResult("hello", 87);

        MainFlowUseCase useCase = new MainFlowUseCase(runtime, new FakeImagePipeline(), new FakeModelManager(), ocrEngine);
        useCase.refreshSettings(MainViewState.builder().build());

        MainFlowUseCase.RecognitionOutcome outcome = useCase.recognize(null, true, MainViewState.builder()
                .setRecognitionRunning(true)
                .setRecognitionProgress(42)
                .build());

        assertEquals("hello", outcome.getResultText());
        assertEquals("With Confidence: 87%", outcome.getMessage());
        assertEquals("hello", runtime.savedText);
        assertFalse(outcome.getViewState().isRecognitionRunning());
        assertEquals(0, outcome.getViewState().getRecognitionProgress());
        assertTrue(runtime.persistedImageSaved);
        assertSame(null, ocrEngine.lastBitmap);
    }

    @Test
    public void recognize_notReadyReturnsFailureMessageWithoutResult() {
        FakeRuntime runtime = new FakeRuntime();
        runtime.settings = settings(false);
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
        assertNull(runtime.savedText);
    }

    private static OcrSettings settings(boolean persistData) {
        return new OcrSettings("best", 1, Collections.<String, String>emptyMap(), false, Collections.<Language>emptySet(), true, persistData);
    }

    private static class FakeRuntime implements MainFlowRuntime {
        private OcrSettings settings;
        private String languageLabel = "";
        private boolean networkAvailable = true;
        private String downloadPrompt = "prompt";
        private String noInternetMessage = "no internet";
        private String downloadingLanguageMessage = "downloading";
        private String downloadFailedMessage = "download failed";
        private String ocrInitializationFailedMessage = "ocr failed";
        private String imageLoadFailedMessage = "image failed";
        private String recognitionNotReadyMessage = "not ready";
        private String confidenceMessage = "confidence";
        private Bitmap persistedImage;
        private String lastText;
        private String savedText;
        private boolean persistedImageSaved;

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

        @Override
        public Bitmap loadPersistedImage() {
            return persistedImage;
        }

        @Override
        public void savePersistedImage(Bitmap bitmap) {
            persistedImageSaved = true;
            persistedImage = bitmap;
        }

        @Override
        public String getLastText() {
            return lastText;
        }

        @Override
        public void saveLastText(String text) {
            savedText = text;
            lastText = text;
        }
    }

    private static class FakeImagePipeline extends ImagePipeline {
        @Override
        public Bitmap prepareForRecognition(Bitmap bitmap, boolean shouldPreprocess) {
            return bitmap;
        }
    }

    private static class FakeModelManager implements ModelDataManager {
        private Set<Language> missingLanguages = Collections.emptySet();
        private String missingLanguageNames = "";
        private boolean downloadSucceeded = true;
        private String lastDownloadDataType;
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
        public boolean downloadTrainingData(String dataType, Set<Language> languages, OcrModelManager.DownloadListener listener) {
            lastDownloadDataType = dataType;
            lastDownloadLanguages = languages;
            listener.onStart();
            listener.onProgress(50, "10 KB");
            return downloadSucceeded;
        }
    }

    private static class FakeOcrEngine implements OcrEngine {
        private boolean ready = true;
        private boolean throwIllegalState;
        private OcrRecognitionResult result = new OcrRecognitionResult("", 0);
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
