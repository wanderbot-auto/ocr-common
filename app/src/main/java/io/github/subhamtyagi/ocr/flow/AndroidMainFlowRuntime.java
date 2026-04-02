package io.github.subhamtyagi.ocr.flow;

import android.app.Application;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.Locale;

import io.github.subhamtyagi.ocr.R;
import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.settings.OcrSettings;
import io.github.subhamtyagi.ocr.settings.OcrSettingsManager;
import io.github.subhamtyagi.ocr.utils.Utils;

public class AndroidMainFlowRuntime implements MainFlowRuntime {

    private final Application application;
    private final ImagePipeline imagePipeline;
    private final OcrSettingsManager settingsManager;

    public AndroidMainFlowRuntime(Context context,
                                  ImagePipeline imagePipeline,
                                  OcrSettingsManager settingsManager) {
        this.application = (Application) context.getApplicationContext();
        this.imagePipeline = imagePipeline;
        this.settingsManager = settingsManager;
    }

    @Override
    public OcrSettings loadSettings() {
        return settingsManager.load(application);
    }

    @Override
    public String getLanguageLabel(OcrSettings settings) {
        return settingsManager.getSelectedLanguagesLabel(settings);
    }

    @Override
    public boolean isNetworkAvailable() {
        return Utils.isNetworkAvailable(application);
    }

    @Override
    public boolean isWifiConnected() {
        return Utils.isWifiConnected(application);
    }

    @Override
    public String formatDownloadPrompt(String missingLanguageNames) {
        return String.format(application.getString(R.string.download_description), missingLanguageNames);
    }

    @Override
    public String getNoInternetMessage() {
        return application.getString(R.string.you_are_not_connected_to_internet);
    }

    @Override
    public String getDownloadingLanguageMessage() {
        return application.getString(R.string.downloading_language);
    }

    @Override
    public String formatDownloadProgress(int percentage, String size) {
        return String.format(Locale.getDefault(), "%d%s%s.", percentage,
                application.getString(R.string.percentage_downloaded), size);
    }

    @Override
    public String getDownloadFailedMessage() {
        return "Download failed";
    }

    @Override
    public String getOcrInitializationFailedMessage() {
        return "Failed to initialize OCR";
    }

    @Override
    public String getImageLoadFailedMessage() {
        return "Unable to load image";
    }

    @Override
    public String getRecognitionNotReadyMessage() {
        return "OCR is not ready yet";
    }

    @Override
    public String getConfidenceMessage(int accuracy) {
        return "With Confidence: " + accuracy + "%";
    }

    @Override
    @Nullable
    public Bitmap loadBitmap(Uri imageUri) {
        return imagePipeline.loadBitmap(application, imageUri);
    }
}
