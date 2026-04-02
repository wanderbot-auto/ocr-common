package io.github.subhamtyagi.ocr.ocr;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OcrTextLine {

    private final String text;
    private final TextBounds bounds;
    private final float confidence;
    private final List<OcrWordBox> words;

    public OcrTextLine(String text, TextBounds bounds, float confidence, List<OcrWordBox> words) {
        this.text = text;
        this.bounds = bounds;
        this.confidence = confidence;
        this.words = Collections.unmodifiableList(new ArrayList<>(words));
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

    public List<OcrWordBox> getWords() {
        return words;
    }
}
