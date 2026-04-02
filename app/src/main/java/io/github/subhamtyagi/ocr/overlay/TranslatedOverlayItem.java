package io.github.subhamtyagi.ocr.overlay;

import io.github.subhamtyagi.ocr.ocr.TextBounds;

public class TranslatedOverlayItem extends OverlayItem {

    private final String translatedText;
    private final boolean translated;

    public TranslatedOverlayItem(String id,
                                 String text,
                                 TextBounds sourceBounds,
                                 float confidence,
                                 String translatedText,
                                 boolean translated) {
        super(id, text, sourceBounds, confidence);
        this.translatedText = translatedText;
        this.translated = translated;
    }

    public String getTranslatedText() {
        return translatedText;
    }

    public boolean isTranslated() {
        return translated;
    }
}
