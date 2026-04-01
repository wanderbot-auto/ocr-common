package io.github.subhamtyagi.ocr.ocr;

public class OcrRecognitionResult {

    private final String text;
    private final int accuracy;

    public OcrRecognitionResult(String text, int accuracy) {
        this.text = text;
        this.accuracy = accuracy;
    }

    public String getText() {
        return text;
    }

    public int getAccuracy() {
        return accuracy;
    }
}
