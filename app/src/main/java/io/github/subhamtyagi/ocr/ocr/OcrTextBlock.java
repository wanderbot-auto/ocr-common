package io.github.subhamtyagi.ocr.ocr;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OcrTextBlock {

    private final String text;
    private final TextBounds bounds;
    private final float confidence;
    private final List<OcrTextLine> lines;

    public OcrTextBlock(String text, TextBounds bounds, float confidence, List<OcrTextLine> lines) {
        this.text = text;
        this.bounds = bounds;
        this.confidence = confidence;
        this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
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

    public List<OcrTextLine> getLines() {
        return lines;
    }
}
