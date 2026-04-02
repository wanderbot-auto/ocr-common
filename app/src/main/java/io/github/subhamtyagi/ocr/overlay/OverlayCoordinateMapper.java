package io.github.subhamtyagi.ocr.overlay;

import android.graphics.RectF;

import io.github.subhamtyagi.ocr.ocr.TextBounds;

public class OverlayCoordinateMapper {

    public RectF map(TextBounds bounds, int sourceWidth, int sourceHeight, int viewWidth, int viewHeight) {
        if (bounds == null || sourceWidth <= 0 || sourceHeight <= 0 || viewWidth <= 0 || viewHeight <= 0) {
            return new RectF();
        }
        float scale = Math.min((float) viewWidth / sourceWidth, (float) viewHeight / sourceHeight);
        float horizontalOffset = (viewWidth - (sourceWidth * scale)) / 2f;
        float verticalOffset = (viewHeight - (sourceHeight * scale)) / 2f;
        return new RectF(
                horizontalOffset + (bounds.getLeft() * scale),
                verticalOffset + (bounds.getTop() * scale),
                horizontalOffset + (bounds.getRight() * scale),
                verticalOffset + (bounds.getBottom() * scale)
        );
    }
}
