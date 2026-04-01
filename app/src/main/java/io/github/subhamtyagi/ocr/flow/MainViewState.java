package io.github.subhamtyagi.ocr.flow;

import android.graphics.Bitmap;

import androidx.annotation.Nullable;

public class MainViewState {

    private final String languageLabel;
    private final boolean historyVisible;
    @Nullable
    private final Bitmap displayedImage;
    private final boolean downloadVisible;
    private final int downloadProgress;
    private final String downloadMessage;
    private final boolean recognitionRunning;
    private final int recognitionProgress;

    private MainViewState(Builder builder) {
        this.languageLabel = builder.languageLabel;
        this.historyVisible = builder.historyVisible;
        this.displayedImage = builder.displayedImage;
        this.downloadVisible = builder.downloadVisible;
        this.downloadProgress = builder.downloadProgress;
        this.downloadMessage = builder.downloadMessage;
        this.recognitionRunning = builder.recognitionRunning;
        this.recognitionProgress = builder.recognitionProgress;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder buildUpon() {
        return new Builder(this);
    }

    public String getLanguageLabel() {
        return languageLabel;
    }

    public boolean isHistoryVisible() {
        return historyVisible;
    }

    @Nullable
    public Bitmap getDisplayedImage() {
        return displayedImage;
    }

    public boolean isDownloadVisible() {
        return downloadVisible;
    }

    public int getDownloadProgress() {
        return downloadProgress;
    }

    public String getDownloadMessage() {
        return downloadMessage;
    }

    public boolean isRecognitionRunning() {
        return recognitionRunning;
    }

    public int getRecognitionProgress() {
        return recognitionProgress;
    }

    public static class Builder {
        private String languageLabel = "";
        private boolean historyVisible;
        @Nullable
        private Bitmap displayedImage;
        private boolean downloadVisible;
        private int downloadProgress;
        private String downloadMessage = "";
        private boolean recognitionRunning;
        private int recognitionProgress;

        Builder() {
        }

        Builder(MainViewState state) {
            languageLabel = state.languageLabel;
            historyVisible = state.historyVisible;
            displayedImage = state.displayedImage;
            downloadVisible = state.downloadVisible;
            downloadProgress = state.downloadProgress;
            downloadMessage = state.downloadMessage;
            recognitionRunning = state.recognitionRunning;
            recognitionProgress = state.recognitionProgress;
        }

        public Builder setLanguageLabel(String languageLabel) {
            this.languageLabel = languageLabel;
            return this;
        }

        public Builder setHistoryVisible(boolean historyVisible) {
            this.historyVisible = historyVisible;
            return this;
        }

        public Builder setDisplayedImage(@Nullable Bitmap displayedImage) {
            this.displayedImage = displayedImage;
            return this;
        }

        public Builder setDownloadVisible(boolean downloadVisible) {
            this.downloadVisible = downloadVisible;
            return this;
        }

        public Builder setDownloadProgress(int downloadProgress) {
            this.downloadProgress = downloadProgress;
            return this;
        }

        public Builder setDownloadMessage(String downloadMessage) {
            this.downloadMessage = downloadMessage;
            return this;
        }

        public Builder setRecognitionRunning(boolean recognitionRunning) {
            this.recognitionRunning = recognitionRunning;
            return this;
        }

        public Builder setRecognitionProgress(int recognitionProgress) {
            this.recognitionProgress = recognitionProgress;
            return this;
        }

        public MainViewState build() {
            return new MainViewState(this);
        }
    }
}
