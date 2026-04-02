package io.github.subhamtyagi.ocr.flow;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.model.ModelDataManager;
import io.github.subhamtyagi.ocr.ocr.OcrEngine;
import io.github.subhamtyagi.ocr.settings.OcrSettingsManager;

public class LiveOcrViewModelFactory implements ViewModelProvider.Factory {

    private final Application application;
    private final OcrSettingsManager settingsManager;
    private final ModelDataManager modelManager;
    private final OcrEngine ocrEngine;
    private final ImagePipeline imagePipeline;

    public LiveOcrViewModelFactory(Application application,
                                   OcrSettingsManager settingsManager,
                                   ModelDataManager modelManager,
                                   OcrEngine ocrEngine,
                                   ImagePipeline imagePipeline) {
        this.application = application;
        this.settingsManager = settingsManager;
        this.modelManager = modelManager;
        this.ocrEngine = ocrEngine;
        this.imagePipeline = imagePipeline;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LiveOcrViewModel.class)) {
            return (T) new LiveOcrViewModel(application, settingsManager, modelManager, ocrEngine, imagePipeline);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
