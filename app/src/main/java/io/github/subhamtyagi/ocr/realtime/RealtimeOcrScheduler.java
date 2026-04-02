package io.github.subhamtyagi.ocr.realtime;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RealtimeOcrScheduler<T> {

    public interface Processor<T> {
        T process(RealtimeFramePayload payload);
    }

    public interface Listener<T> {
        void onAnalysisStarted(long frameId);

        void onAnalysisCompleted(RealtimeFramePayload payload, T result);

        void onAnalysisFailed(RealtimeFramePayload payload, Throwable throwable);
    }

    private final FrameProcessingPolicy policy;
    private final Processor<T> processor;
    private final Listener<T> listener;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private RealtimeFramePayload pendingFrame;
    private boolean processing;
    private boolean paused;
    private long lastAcceptedAtMs = Long.MIN_VALUE;
    private long latestAcceptedFrameId = -1L;

    public RealtimeOcrScheduler(FrameProcessingPolicy policy, Processor<T> processor, Listener<T> listener) {
        this.policy = policy;
        this.processor = processor;
        this.listener = listener;
    }

    public synchronized void submit(RealtimeFramePayload payload) {
        if (paused) {
            return;
        }
        if (payload.getTimestampMs() - lastAcceptedAtMs < policy.getMinAnalysisIntervalMs()) {
            return;
        }
        pendingFrame = payload;
        latestAcceptedFrameId = payload.getFrameId();
        lastAcceptedAtMs = payload.getTimestampMs();
        drainLocked();
    }

    public synchronized void setPaused(boolean paused) {
        this.paused = paused;
        if (!paused) {
            drainLocked();
        }
    }

    public synchronized void shutdown() {
        pendingFrame = null;
        processing = false;
        executorService.shutdownNow();
    }

    private synchronized void drainLocked() {
        if (processing || paused || pendingFrame == null) {
            return;
        }
        RealtimeFramePayload nextFrame = pendingFrame;
        pendingFrame = null;
        processing = true;
        executorService.submit(() -> processFrame(nextFrame));
    }

    private void processFrame(RealtimeFramePayload payload) {
        listener.onAnalysisStarted(payload.getFrameId());
        try {
            T result = processor.process(payload);
            boolean deliver;
            synchronized (this) {
                deliver = payload.getFrameId() == latestAcceptedFrameId && pendingFrame == null;
                processing = false;
            }
            if (deliver) {
                listener.onAnalysisCompleted(payload, result);
            }
        } catch (Throwable throwable) {
            synchronized (this) {
                processing = false;
            }
            listener.onAnalysisFailed(payload, throwable);
        }
        synchronized (this) {
            drainLocked();
        }
    }
}
