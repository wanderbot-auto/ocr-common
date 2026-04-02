package io.github.subhamtyagi.ocr.settings;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import io.github.subhamtyagi.ocr.utils.Language;

public class OcrSettings {

    private final Set<Language> languages;
    private final int preprocessingLevel;
    private final long liveModeIntervalMs;
    private final boolean liveOverlayVisibleByDefault;
    private final boolean wifiOnlyAutoDownloadEnabled;
    private final boolean autoStartLiveOcr;

    public OcrSettings(Set<Language> languages,
                       int preprocessingLevel,
                       long liveModeIntervalMs,
                       boolean liveOverlayVisibleByDefault,
                       boolean wifiOnlyAutoDownloadEnabled,
                       boolean autoStartLiveOcr) {
        this.languages = Collections.unmodifiableSet(new HashSet<>(languages));
        this.preprocessingLevel = preprocessingLevel;
        this.liveModeIntervalMs = liveModeIntervalMs;
        this.liveOverlayVisibleByDefault = liveOverlayVisibleByDefault;
        this.wifiOnlyAutoDownloadEnabled = wifiOnlyAutoDownloadEnabled;
        this.autoStartLiveOcr = autoStartLiveOcr;
    }

    public Set<Language> getLanguages() {
        return languages;
    }

    public boolean isPreprocessImage() {
        return preprocessingLevel > 0;
    }

    public int getPreprocessingLevel() {
        return preprocessingLevel;
    }

    public long getLiveModeIntervalMs() {
        return liveModeIntervalMs;
    }

    public boolean isLiveOverlayVisibleByDefault() {
        return liveOverlayVisibleByDefault;
    }

    public boolean isWifiOnlyAutoDownloadEnabled() {
        return wifiOnlyAutoDownloadEnabled;
    }

    public boolean shouldAutoStartLiveOcr() {
        return autoStartLiveOcr;
    }
}
