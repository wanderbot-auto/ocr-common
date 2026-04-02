package io.github.subhamtyagi.ocr.overlay;

import io.github.subhamtyagi.ocr.ocr.TextBounds;

public class OverlayItem {

    private final String id;
    private final String text;
    private final TextBounds sourceBounds;
    private final float confidence;

    public OverlayItem(String id, String text, TextBounds sourceBounds, float confidence) {
        this.id = id;
        this.text = text;
        this.sourceBounds = sourceBounds;
        this.confidence = confidence;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public TextBounds getSourceBounds() {
        return sourceBounds;
    }

    public float getConfidence() {
        return confidence;
    }
}
