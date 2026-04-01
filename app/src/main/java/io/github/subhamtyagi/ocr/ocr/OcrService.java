package io.github.subhamtyagi.ocr.ocr;

import android.graphics.Bitmap;
import android.text.Html;

import com.googlecode.tesseract.android.TessBaseAPI;

import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.settings.OcrSettings;

public class OcrService implements OcrEngine {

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
                modelManager.getBaseDirectory(settings.getTrainingDataType()).getAbsolutePath(),
                settings.getLanguages(),
                settings.getPageSegMode(),
                settings.getParameters(),
                settings.isExtraParametersEnabled(),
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
        String rawText = imageTextReader.getTextFromBitmap(bitmap);
        String cleanText = Html.fromHtml(rawText).toString().trim();
        return new OcrRecognitionResult(cleanText, imageTextReader.getAccuracy());
    }

    @Override
    public void shutdown() {
        if (imageTextReader != null) {
            imageTextReader.tearDownEverything();
            imageTextReader = null;
        }
    }
}
