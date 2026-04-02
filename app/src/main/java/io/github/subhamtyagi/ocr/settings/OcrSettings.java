package io.github.subhamtyagi.ocr.settings;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import io.github.subhamtyagi.ocr.utils.Language;

public class OcrSettings {

    private final String trainingDataType;
    private final int pageSegMode;
    private final Map<String, String> parameters;
    private final boolean extraParametersEnabled;
    private final Set<Language> languages;
    private final boolean preprocessImage;
    private final boolean persistData;
    private final long liveModeIntervalMs;

    public OcrSettings(String trainingDataType,
                       int pageSegMode,
                       Map<String, String> parameters,
                       boolean extraParametersEnabled,
                       Set<Language> languages,
                       boolean preprocessImage,
                       boolean persistData,
                       long liveModeIntervalMs) {
        this.trainingDataType = trainingDataType;
        this.pageSegMode = pageSegMode;
        this.parameters = Collections.unmodifiableMap(new HashMap<>(parameters));
        this.extraParametersEnabled = extraParametersEnabled;
        this.languages = Collections.unmodifiableSet(new HashSet<>(languages));
        this.preprocessImage = preprocessImage;
        this.persistData = persistData;
        this.liveModeIntervalMs = liveModeIntervalMs;
    }

    public String getTrainingDataType() {
        return trainingDataType;
    }

    public int getPageSegMode() {
        return pageSegMode;
    }

    public Map<String, String> getParameters() {
        return parameters;
    }

    public boolean isExtraParametersEnabled() {
        return extraParametersEnabled;
    }

    public Set<Language> getLanguages() {
        return languages;
    }

    public boolean isPreprocessImage() {
        return preprocessImage;
    }

    public boolean isPersistData() {
        return persistData;
    }

    public long getLiveModeIntervalMs() {
        return liveModeIntervalMs;
    }
}
