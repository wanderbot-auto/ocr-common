package io.github.subhamtyagi.ocr.flow;

import android.graphics.Bitmap;
import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Set;

import io.github.subhamtyagi.ocr.utils.Language;

public class MainViewModel extends ViewModel implements MainFlowController.View {

    private final MutableLiveData<MainViewState> viewState = new MutableLiveData<>(MainViewState.builder().build());
    private final MutableLiveData<UiEvent<MainEffect>> effects = new MutableLiveData<>();
    private final MainFlowController controller;
    private boolean started;

    public MainViewModel(MainFlowUseCase useCase) {
        controller = new MainFlowController(this, useCase);
        useCase.setProgressNotifier(controller);
    }

    public LiveData<MainViewState> getViewState() {
        return viewState;
    }

    public LiveData<UiEvent<MainEffect>> getEffects() {
        return effects;
    }

    public void start() {
        if (started) {
            return;
        }
        started = true;
        controller.start();
    }

    public void reloadSettings() {
        controller.reloadSettings();
    }

    public void onScanRequested() {
        controller.onScanRequested();
    }

    public void onRetryRequested(Bitmap bitmap) {
        controller.onRetryRequested(bitmap);
    }

    public void onImageSelected(Uri imageUri) {
        controller.onImageSelected(imageUri);
    }

    public void onDownloadConfirmed(Set<Language> missingLanguages) {
        controller.onDownloadConfirmed(missingLanguages);
    }

    public String getLastText() {
        return controller.getLastText();
    }

    @Override
    public void render(MainViewState state) {
        viewState.postValue(state);
    }

    @Override
    public void requestImageSelection() {
        effects.postValue(new UiEvent<>(new MainEffect.RequestImageSelection()));
    }

    @Override
    public void showDownloadPrompt(Set<Language> missingLanguages, String message) {
        effects.postValue(new UiEvent<>(new MainEffect.ShowDownloadPrompt(missingLanguages, message)));
    }

    @Override
    public void showMessage(String message) {
        effects.postValue(new UiEvent<>(new MainEffect.ShowMessage(message)));
    }

    @Override
    public void showOcrResult(String text) {
        effects.postValue(new UiEvent<>(new MainEffect.ShowOcrResult(text)));
    }

    @Override
    protected void onCleared() {
        controller.destroy();
    }
}
