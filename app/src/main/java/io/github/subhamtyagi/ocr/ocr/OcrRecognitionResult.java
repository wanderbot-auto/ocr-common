package io.github.subhamtyagi.ocr.ocr;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OcrRecognitionResult {

    private final String text;
    private final int accuracy;
    private final List<OcrTextBlock> blocks;

    public OcrRecognitionResult(String text, int accuracy, List<OcrTextBlock> blocks) {
        this.text = text;
        this.accuracy = accuracy;
        this.blocks = Collections.unmodifiableList(new ArrayList<>(blocks));
    }

    public String getText() {
        return text;
    }

    public int getAccuracy() {
        return accuracy;
    }

    public List<OcrTextBlock> getBlocks() {
        return blocks;
    }
}
