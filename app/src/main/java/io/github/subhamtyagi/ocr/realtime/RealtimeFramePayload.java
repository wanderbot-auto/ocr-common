package io.github.subhamtyagi.ocr.realtime;

import android.graphics.Bitmap;

public class RealtimeFramePayload {

    private final long frameId;
    private final long timestampMs;
    private final Bitmap bitmap;

    public RealtimeFramePayload(long frameId, long timestampMs, Bitmap bitmap) {
        this.frameId = frameId;
        this.timestampMs = timestampMs;
        this.bitmap = bitmap;
    }

    public long getFrameId() {
        return frameId;
    }

    public long getTimestampMs() {
        return timestampMs;
    }

    public Bitmap getBitmap() {
        return bitmap;
    }
}
