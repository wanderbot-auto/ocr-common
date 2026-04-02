package io.github.subhamtyagi.ocr.realtime;

import android.graphics.Bitmap;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.ocr.OcrRecognitionResult;
import io.github.subhamtyagi.ocr.ocr.OcrTextBlock;
import io.github.subhamtyagi.ocr.ocr.OcrTextLine;
import io.github.subhamtyagi.ocr.ocr.OcrEngine;
import io.github.subhamtyagi.ocr.overlay.OverlayItem;
import io.github.subhamtyagi.ocr.settings.OcrSettings;

public class LiveOcrUseCase {

    private final ImagePipeline imagePipeline;
    private final OcrEngine ocrEngine;
    private volatile OcrSettings settings;

    public LiveOcrUseCase(ImagePipeline imagePipeline, OcrEngine ocrEngine) {
        this.imagePipeline = imagePipeline;
        this.ocrEngine = ocrEngine;
    }

    public void updateSettings(OcrSettings settings) {
        this.settings = settings;
    }

    public long getFrameIntervalMs() {
        return settings != null ? settings.getLiveModeIntervalMs() : 600L;
    }

    public LiveOcrSnapshot recognize(Bitmap bitmap) {
        OcrSettings currentSettings = settings;
        Bitmap preparedBitmap = currentSettings != null && currentSettings.isPreprocessImage()
                ? imagePipeline.prepareForRecognition(bitmap, true)
                : bitmap;
        OcrRecognitionResult result = ocrEngine.recognize(preparedBitmap);
        return new LiveOcrSnapshot(
                result.getText(),
                result.getAccuracy(),
                preparedBitmap.getWidth(),
                preparedBitmap.getHeight(),
                toOverlayItems(result)
        );
    }

    private List<OverlayItem> toOverlayItems(OcrRecognitionResult result) {
        List<OverlayItem> items = new ArrayList<>();
        int index = 0;
        for (OcrTextBlock block : result.getBlocks()) {
            if (block.getLines().isEmpty()) {
                if (!TextUtils.isEmpty(block.getText())) {
                    items.add(new OverlayItem("block-" + index++, block.getText(), block.getBounds(), block.getConfidence()));
                }
                continue;
            }
            for (OcrTextLine line : block.getLines()) {
                if (!TextUtils.isEmpty(line.getText())) {
                    items.add(new OverlayItem("line-" + index++, line.getText(), line.getBounds(), line.getConfidence()));
                }
            }
        }
        return items;
    }
}
