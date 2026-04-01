package io.github.subhamtyagi.ocr.model;

import java.util.Set;

import io.github.subhamtyagi.ocr.settings.OcrSettings;
import io.github.subhamtyagi.ocr.utils.Language;

public interface ModelDataManager {

    Set<Language> getMissingLanguages(OcrSettings settings);

    String getMissingLanguageNames(Set<Language> languages);

    boolean downloadTrainingData(String dataType, Set<Language> languages, OcrModelManager.DownloadListener listener);
}
