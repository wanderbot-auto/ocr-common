package io.github.subhamtyagi.ocr.flow;

import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.Nullable;

import io.github.subhamtyagi.ocr.settings.OcrSettings;

public interface MainFlowRuntime {

    OcrSettings loadSettings();

    String getLanguageLabel(OcrSettings settings);

    boolean isNetworkAvailable();

    String formatDownloadPrompt(String missingLanguageNames);

    String getNoInternetMessage();

    String getDownloadingLanguageMessage();

    String formatDownloadProgress(int percentage, String size);

    String getDownloadFailedMessage();

    String getOcrInitializationFailedMessage();

    String getImageLoadFailedMessage();

    String getRecognitionNotReadyMessage();

    String getConfidenceMessage(int accuracy);

    @Nullable
    Bitmap loadBitmap(Uri imageUri);

    @Nullable
    Bitmap loadPersistedImage();

    void savePersistedImage(Bitmap bitmap);

    String getLastText();

    void saveLastText(String text);
}
