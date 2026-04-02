package io.github.subhamtyagi.ocr.settings;

import android.content.Context;

import java.util.Set;
import java.util.stream.Collectors;

import io.github.subhamtyagi.ocr.utils.Language;
import io.github.subhamtyagi.ocr.utils.Utils;

public class OcrSettingsManager {

    public OcrSettings load(Context context) {
        Set<Language> languages = Utils.getStartupLanguages(context);
        Utils.setLastUsedLanguage(context, languages);
        return new OcrSettings(
                languages,
                Utils.getPreprocessingLevel(),
                Utils.getLiveModeIntervalMs(),
                Utils.isLiveOverlayVisibleByDefault(),
                Utils.isWifiOnlyAutoDownloadEnabled(),
                Utils.shouldAutoStartLiveOcr()
        );
    }

    public String getSelectedLanguagesLabel(Context context) {
        return getSelectedLanguagesLabel(load(context));
    }

    public String getSelectedLanguagesLabel(OcrSettings settings) {
        return settings.getLanguages().stream()
                .map(Language::getName)
                .sorted()
                .collect(Collectors.joining(", "));
    }
}
