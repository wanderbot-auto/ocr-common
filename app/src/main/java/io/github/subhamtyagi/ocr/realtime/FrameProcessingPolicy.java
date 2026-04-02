package io.github.subhamtyagi.ocr.realtime;

public class FrameProcessingPolicy {

    private final long minAnalysisIntervalMs;

    public FrameProcessingPolicy(long minAnalysisIntervalMs) {
        this.minAnalysisIntervalMs = minAnalysisIntervalMs;
    }

    public long getMinAnalysisIntervalMs() {
        return minAnalysisIntervalMs;
    }
}
