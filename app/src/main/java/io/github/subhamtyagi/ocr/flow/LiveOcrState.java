package io.github.subhamtyagi.ocr.flow;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.github.subhamtyagi.ocr.overlay.OverlayItem;

public class LiveOcrState {

    private final String languageLabel;
    private final boolean permissionRequired;
    private final boolean ocrReady;
    private final boolean paused;
    private final boolean autoStartEnabledByDefault;
    private final boolean analyzing;
    private final boolean overlayVisible;
    private final boolean downloadVisible;
    private final int downloadProgress;
    private final String downloadMessage;
    private final String statusMessage;
    private final int sourceWidth;
    private final int sourceHeight;
    private final List<OverlayItem> overlayItems;

    private LiveOcrState(Builder builder) {
        languageLabel = builder.languageLabel;
        permissionRequired = builder.permissionRequired;
        ocrReady = builder.ocrReady;
        paused = builder.paused;
        autoStartEnabledByDefault = builder.autoStartEnabledByDefault;
        analyzing = builder.analyzing;
        overlayVisible = builder.overlayVisible;
        downloadVisible = builder.downloadVisible;
        downloadProgress = builder.downloadProgress;
        downloadMessage = builder.downloadMessage;
        statusMessage = builder.statusMessage;
        sourceWidth = builder.sourceWidth;
        sourceHeight = builder.sourceHeight;
        overlayItems = Collections.unmodifiableList(new ArrayList<>(builder.overlayItems));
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

    public boolean isPermissionRequired() {
        return permissionRequired;
    }

    public boolean isOcrReady() {
        return ocrReady;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isAutoStartEnabledByDefault() {
        return autoStartEnabledByDefault;
    }

    public boolean isAnalyzing() {
        return analyzing;
    }

    public boolean isOverlayVisible() {
        return overlayVisible;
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

    public String getStatusMessage() {
        return statusMessage;
    }

    public int getSourceWidth() {
        return sourceWidth;
    }

    public int getSourceHeight() {
        return sourceHeight;
    }

    public List<OverlayItem> getOverlayItems() {
        return overlayItems;
    }

    public boolean canStartCamera() {
        return !permissionRequired && ocrReady;
    }

    public static class Builder {
        private String languageLabel = "";
        private boolean permissionRequired = true;
        private boolean ocrReady;
        private boolean paused;
        private boolean autoStartEnabledByDefault = true;
        private boolean analyzing;
        private boolean overlayVisible = true;
        private boolean downloadVisible;
        private int downloadProgress;
        private String downloadMessage = "";
        private String statusMessage = "";
        private int sourceWidth;
        private int sourceHeight;
        private List<OverlayItem> overlayItems = Collections.emptyList();

        Builder() {
        }

        Builder(LiveOcrState state) {
            languageLabel = state.languageLabel;
            permissionRequired = state.permissionRequired;
            ocrReady = state.ocrReady;
            paused = state.paused;
            autoStartEnabledByDefault = state.autoStartEnabledByDefault;
            analyzing = state.analyzing;
            overlayVisible = state.overlayVisible;
            downloadVisible = state.downloadVisible;
            downloadProgress = state.downloadProgress;
            downloadMessage = state.downloadMessage;
            statusMessage = state.statusMessage;
            sourceWidth = state.sourceWidth;
            sourceHeight = state.sourceHeight;
            overlayItems = state.overlayItems;
        }

        public Builder setLanguageLabel(String languageLabel) {
            this.languageLabel = languageLabel;
            return this;
        }

        public Builder setPermissionRequired(boolean permissionRequired) {
            this.permissionRequired = permissionRequired;
            return this;
        }

        public Builder setOcrReady(boolean ocrReady) {
            this.ocrReady = ocrReady;
            return this;
        }

        public Builder setPaused(boolean paused) {
            this.paused = paused;
            return this;
        }

        public Builder setAutoStartEnabledByDefault(boolean autoStartEnabledByDefault) {
            this.autoStartEnabledByDefault = autoStartEnabledByDefault;
            return this;
        }

        public Builder setAnalyzing(boolean analyzing) {
            this.analyzing = analyzing;
            return this;
        }

        public Builder setOverlayVisible(boolean overlayVisible) {
            this.overlayVisible = overlayVisible;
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

        public Builder setStatusMessage(String statusMessage) {
            this.statusMessage = statusMessage;
            return this;
        }

        public Builder setSourceWidth(int sourceWidth) {
            this.sourceWidth = sourceWidth;
            return this;
        }

        public Builder setSourceHeight(int sourceHeight) {
            this.sourceHeight = sourceHeight;
            return this;
        }

        public Builder setOverlayItems(List<OverlayItem> overlayItems) {
            this.overlayItems = overlayItems == null ? Collections.emptyList() : overlayItems;
            return this;
        }

        public LiveOcrState build() {
            return new LiveOcrState(this);
        }
    }
}
