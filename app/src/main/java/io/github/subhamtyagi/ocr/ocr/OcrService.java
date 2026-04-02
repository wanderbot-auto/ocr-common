package io.github.subhamtyagi.ocr.ocr;

import android.graphics.Bitmap;

import com.googlecode.tesseract.android.TessBaseAPI;

import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.settings.OcrSettings;

public class OcrService implements OcrEngine {

    // Sparse text is a better fit for live camera frames than document-oriented page modes.
    private static final int DEFAULT_PAGE_SEG_MODE = 11;

    private final OcrModelManager modelManager;
    private TessBaseAPI.ProgressNotifier progressNotifier;
    private ImageTextReader imageTextReader;

    public OcrService(OcrModelManager modelManager, TessBaseAPI.ProgressNotifier progressNotifier) {
        this.modelManager = modelManager;
        this.progressNotifier = progressNotifier;
    }

    @Override
    public void setProgressNotifier(TessBaseAPI.ProgressNotifier progressNotifier) {
        this.progressNotifier = progressNotifier;
    }

    @Override
    public boolean isReady() {
        return imageTextReader != null && imageTextReader.isSuccess();
    }

    @Override
    public void initialize(OcrSettings settings) throws OcrInitializationException {
        shutdown();
        ImageTextReader nextReader = ImageTextReader.getInstance(
                modelManager.getBaseDirectory().getAbsolutePath(),
                settings.getLanguages(),
                DEFAULT_PAGE_SEG_MODE,
                progressNotifier
        );
        if (nextReader == null || !nextReader.isSuccess()) {
            imageTextReader = null;
            throw new OcrInitializationException("Failed to initialize OCR service");
        }
        imageTextReader = nextReader;
    }

    @Override
    public OcrRecognitionResult recognize(Bitmap bitmap) {
        if (!isReady()) {
            throw new IllegalStateException("OCR service is not initialized");
        }
        return imageTextReader.recognize(bitmap);
    }

    @Override
    public void shutdown() {
        if (imageTextReader != null) {
            imageTextReader.tearDownEverything();
            imageTextReader = null;
        }
    }
}
