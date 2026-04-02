package io.github.subhamtyagi.ocr.ocr;

import android.graphics.Rect;
import android.text.TextUtils;

import com.googlecode.tesseract.android.ResultIterator;
import com.googlecode.tesseract.android.TessBaseAPI;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class OcrResultParser {

    private OcrResultParser() {
    }

    static List<OcrTextBlock> parse(ResultIterator iterator) {
        if (iterator == null) {
            return Collections.emptyList();
        }

        List<OcrTextBlock> blocks = new ArrayList<>();
        List<OcrTextLine> currentLines = new ArrayList<>();
        List<OcrWordBox> currentWords = new ArrayList<>();
        StringBuilder currentLineText = new StringBuilder();
        StringBuilder currentBlockText = new StringBuilder();
        TextBounds currentLineBounds = null;
        TextBounds currentBlockBounds = null;
        float currentLineConfidence = 0f;
        float currentBlockConfidence = 0f;
        int currentLineWordCount = 0;
        int currentBlockLineCount = 0;

        int wordLevel = TessBaseAPI.PageIteratorLevel.RIL_WORD;
        int lineLevel = TessBaseAPI.PageIteratorLevel.RIL_TEXTLINE;
        int blockLevel = TessBaseAPI.PageIteratorLevel.RIL_BLOCK;

        iterator.begin();
        boolean hasNext = true;
        while (hasNext) {
            if (iterator.isAtBeginningOf(blockLevel)) {
                currentLines = new ArrayList<>();
                currentBlockText = new StringBuilder();
                currentBlockConfidence = 0f;
                currentBlockLineCount = 0;
                currentBlockBounds = toBounds(iterator.getBoundingRect(blockLevel));
            }
            if (iterator.isAtBeginningOf(lineLevel)) {
                currentWords = new ArrayList<>();
                currentLineText = new StringBuilder();
                currentLineConfidence = 0f;
                currentLineWordCount = 0;
                currentLineBounds = toBounds(iterator.getBoundingRect(lineLevel));
            }

            String wordText = trim(iterator.getUTF8Text(wordLevel));
            if (!TextUtils.isEmpty(wordText)) {
                float wordConfidence = iterator.confidence(wordLevel);
                currentWords.add(new OcrWordBox(wordText, toBounds(iterator.getBoundingRect(wordLevel)), wordConfidence));
                appendToken(currentLineText, wordText, " ");
                currentLineConfidence += wordConfidence;
                currentLineWordCount++;
            }

            if (iterator.isAtFinalElement(lineLevel, wordLevel)) {
                String lineText = currentLineText.toString();
                if (!TextUtils.isEmpty(lineText)) {
                    OcrTextLine line = new OcrTextLine(
                            lineText,
                            currentLineBounds,
                            currentLineWordCount == 0 ? 0f : currentLineConfidence / currentLineWordCount,
                            currentWords
                    );
                    currentLines.add(line);
                    appendToken(currentBlockText, lineText, "\n");
                    currentBlockConfidence += line.getConfidence();
                    currentBlockLineCount++;
                }
            }

            if (iterator.isAtFinalElement(blockLevel, wordLevel)) {
                String blockText = currentBlockText.toString();
                if (!TextUtils.isEmpty(blockText)) {
                    blocks.add(new OcrTextBlock(
                            blockText,
                            currentBlockBounds,
                            currentBlockLineCount == 0 ? 0f : currentBlockConfidence / currentBlockLineCount,
                            currentLines
                    ));
                }
            }

            hasNext = iterator.next(wordLevel);
        }
        iterator.delete();
        return blocks;
    }

    private static void appendToken(StringBuilder builder, String value, String separator) {
        if (builder.length() > 0) {
            builder.append(separator);
        }
        builder.append(value);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static TextBounds toBounds(Rect rect) {
        if (rect == null) {
            return new TextBounds(0, 0, 0, 0);
        }
        return new TextBounds(rect.left, rect.top, rect.right, rect.bottom);
    }
}
