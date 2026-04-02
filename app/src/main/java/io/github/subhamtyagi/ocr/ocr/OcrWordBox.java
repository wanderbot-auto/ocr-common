package io.github.subhamtyagi.ocr.ocr;

public class OcrWordBox {

    private final String text;
    private final TextBounds bounds;
    private final float confidence;

    public OcrWordBox(String text, TextBounds bounds, float confidence) {
        this.text = text;
        this.bounds = bounds;
        this.confidence = confidence;
    }

    public String getText() {
        return text;
    }

    public TextBounds getBounds() {
        return bounds;
    }

    public float getConfidence() {
        return confidence;
    }
}
