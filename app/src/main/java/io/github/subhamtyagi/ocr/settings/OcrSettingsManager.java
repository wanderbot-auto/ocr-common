package io.github.subhamtyagi.ocr.settings;

import android.content.Context;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.subhamtyagi.ocr.utils.Language;
import io.github.subhamtyagi.ocr.utils.Utils;

public class OcrSettingsManager {

    public OcrSettings load(Context context) {
        Set<Language> languages = Utils.getTrainingDataLanguages(context);
        Map<String, String> parameters = Utils.getAllParameters();
        return new OcrSettings(
                Utils.getTrainingDataType(),
                Utils.getPageSegMode(),
                parameters,
                Utils.isExtraParameterSet(),
                languages,
                Utils.isPreProcessImage(),
                Utils.isPersistData(),
                Utils.getLiveModeIntervalMs()
        );
    }

    public String getSelectedLanguagesLabel(Context context) {
        return getSelectedLanguagesLabel(load(context));
    }

    public String getSelectedLanguagesLabel(OcrSettings settings) {
        return settings.getLanguages().stream()
                .map(Language::getName)
                .collect(Collectors.joining(", "));
    }
}
