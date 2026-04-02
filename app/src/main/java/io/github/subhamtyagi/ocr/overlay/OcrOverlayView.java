package io.github.subhamtyagi.ocr.overlay;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OcrOverlayView extends View {

    private final Paint boxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boxFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint labelPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelBackgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final OverlayCoordinateMapper coordinateMapper = new OverlayCoordinateMapper();
    private List<OverlayItem> items = Collections.emptyList();
    private int sourceWidth;
    private int sourceHeight;

    public OcrOverlayView(Context context) {
        this(context, null);
    }

    public OcrOverlayView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public OcrOverlayView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        boxPaint.setColor(Color.parseColor("#1AA7EC"));
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(4f);

        boxFillPaint.setColor(Color.parseColor("#221AA7EC"));
        boxFillPaint.setStyle(Paint.Style.FILL);

        labelBackgroundPaint.setColor(Color.parseColor("#CC0F172A"));
        labelBackgroundPaint.setStyle(Paint.Style.FILL);

        labelPaint.setColor(Color.WHITE);
        labelPaint.setTextSize(34f);
    }

    public void setOverlayItems(List<OverlayItem> overlayItems, int sourceWidth, int sourceHeight) {
        this.items = overlayItems == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(overlayItems));
        this.sourceWidth = sourceWidth;
        this.sourceHeight = sourceHeight;
        invalidate();
    }

    public void clear() {
        items = Collections.emptyList();
        sourceWidth = 0;
        sourceHeight = 0;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (OverlayItem item : items) {
            RectF mapped = coordinateMapper.map(item.getSourceBounds(), sourceWidth, sourceHeight, getWidth(), getHeight());
            if (mapped.isEmpty()) {
                continue;
            }
            canvas.drawRoundRect(mapped, 16f, 16f, boxFillPaint);
            canvas.drawRoundRect(mapped, 16f, 16f, boxPaint);
            drawLabel(canvas, item, mapped);
        }
    }

    private void drawLabel(Canvas canvas, OverlayItem item, RectF mapped) {
        String label = item.getText();
        if (label == null || label.isEmpty()) {
            return;
        }
        float textWidth = labelPaint.measureText(label);
        float textHeight = labelPaint.getFontMetrics().bottom - labelPaint.getFontMetrics().top;
        float left = Math.max(0f, mapped.left);
        float top = Math.max(0f, mapped.top - textHeight - 24f);
        RectF background = new RectF(left, top, left + textWidth + 32f, top + textHeight + 16f);
        canvas.drawRoundRect(background, 14f, 14f, labelBackgroundPaint);
        canvas.drawText(label, background.left + 16f, background.bottom - 12f, labelPaint);
    }
}
