package io.github.subhamtyagi.ocr.realtime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.github.subhamtyagi.ocr.overlay.OverlayItem;

public class LiveOcrSnapshot {

    private final String recognizedText;
    private final int accuracy;
    private final int sourceWidth;
    private final int sourceHeight;
    private final List<OverlayItem> overlayItems;

    public LiveOcrSnapshot(String recognizedText,
                           int accuracy,
                           int sourceWidth,
                           int sourceHeight,
                           List<OverlayItem> overlayItems) {
        this.recognizedText = recognizedText;
        this.accuracy = accuracy;
        this.sourceWidth = sourceWidth;
        this.sourceHeight = sourceHeight;
        this.overlayItems = Collections.unmodifiableList(new ArrayList<>(overlayItems));
    }

    public String getRecognizedText() {
        return recognizedText;
    }

    public int getAccuracy() {
        return accuracy;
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
}
