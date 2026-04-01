package io.github.subhamtyagi.ocr.ocr;

import android.graphics.Bitmap;

import com.googlecode.tesseract.android.TessBaseAPI;

import io.github.subhamtyagi.ocr.settings.OcrSettings;

public interface OcrEngine {

    boolean isReady();

    void initialize(OcrSettings settings) throws OcrInitializationException;

    OcrRecognitionResult recognize(Bitmap bitmap);

    void setProgressNotifier(TessBaseAPI.ProgressNotifier progressNotifier);

    void shutdown();
}
