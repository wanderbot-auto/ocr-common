package io.github.subhamtyagi.ocr.camera;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.SystemClock;

import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;

import io.github.subhamtyagi.ocr.realtime.LiveOcrSnapshot;
import io.github.subhamtyagi.ocr.realtime.RealtimeFramePayload;
import io.github.subhamtyagi.ocr.realtime.RealtimeOcrScheduler;

public class CameraFrameSource {

    public interface Listener {
        void onCameraStarted();

        void onCameraError(Throwable throwable);
    }

    private final Context appContext;
    private final ExecutorService cameraExecutor = Executors.newSingleThreadExecutor();
    private final AtomicLong frameCounter = new AtomicLong();
    private ProcessCameraProvider cameraProvider;

    public CameraFrameSource(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public void start(LifecycleOwner lifecycleOwner,
                      PreviewView previewView,
                      BooleanSupplier shouldAnalyzeFrames,
                      RealtimeOcrScheduler<LiveOcrSnapshot> scheduler,
                      Listener listener) {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(appContext);
        cameraProviderFuture.addListener(() -> bindCamera(lifecycleOwner, previewView, shouldAnalyzeFrames, scheduler, listener, cameraProviderFuture),
                ContextCompat.getMainExecutor(appContext));
    }

    public void stop() {
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
        cameraExecutor.shutdownNow();
    }

    private void bindCamera(LifecycleOwner lifecycleOwner,
                            PreviewView previewView,
                            BooleanSupplier shouldAnalyzeFrames,
                            RealtimeOcrScheduler<LiveOcrSnapshot> scheduler,
                            Listener listener,
                            ListenableFuture<ProcessCameraProvider> cameraProviderFuture) {
        try {
            cameraProvider = cameraProviderFuture.get();
            Preview preview = new Preview.Builder().build();
            preview.setSurfaceProvider(previewView.getSurfaceProvider());

            ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build();
            imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> {
                try {
                    if (!shouldAnalyzeFrames.getAsBoolean()) {
                        return;
                    }
                    Bitmap bitmap = ImageProxyBitmapConverter.toBitmap(imageProxy);
                    scheduler.submit(new RealtimeFramePayload(
                            frameCounter.incrementAndGet(),
                            SystemClock.elapsedRealtime(),
                            bitmap
                    ));
                } catch (Throwable throwable) {
                    listener.onCameraError(throwable);
                } finally {
                    imageProxy.close();
                }
            });

            cameraProvider.unbindAll();
            cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis);
            listener.onCameraStarted();
        } catch (ExecutionException | InterruptedException e) {
            listener.onCameraError(e);
        }
    }
}
