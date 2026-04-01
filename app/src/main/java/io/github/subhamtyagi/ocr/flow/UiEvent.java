package io.github.subhamtyagi.ocr.flow;

import androidx.annotation.Nullable;

public class UiEvent<T> {

    private final T content;
    private boolean handled;

    public UiEvent(T content) {
        this.content = content;
    }

    @Nullable
    public T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }
}
