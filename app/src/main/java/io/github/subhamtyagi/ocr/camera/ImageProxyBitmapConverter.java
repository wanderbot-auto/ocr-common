package io.github.subhamtyagi.ocr.camera;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.YuvImage;

import androidx.camera.core.ImageProxy;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

final class ImageProxyBitmapConverter {

    private ImageProxyBitmapConverter() {
    }

    static Bitmap toBitmap(ImageProxy imageProxy) {
        byte[] nv21 = yuv420888ToNv21(imageProxy);
        YuvImage yuvImage = new YuvImage(nv21, ImageFormat.NV21, imageProxy.getWidth(), imageProxy.getHeight(), null);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        yuvImage.compressToJpeg(new Rect(0, 0, imageProxy.getWidth(), imageProxy.getHeight()), 85, outputStream);
        byte[] jpegBytes = outputStream.toByteArray();
        Bitmap bitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.length);
        return rotateIfNeeded(bitmap, imageProxy.getImageInfo().getRotationDegrees());
    }

    private static Bitmap rotateIfNeeded(Bitmap bitmap, int rotationDegrees) {
        if (rotationDegrees == 0) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(rotationDegrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    private static byte[] yuv420888ToNv21(ImageProxy imageProxy) {
        ImageProxy.PlaneProxy[] planes = imageProxy.getPlanes();
        ByteBuffer yBuffer = planes[0].getBuffer();
        ByteBuffer uBuffer = planes[1].getBuffer();
        ByteBuffer vBuffer = planes[2].getBuffer();

        int ySize = yBuffer.remaining();
        int uSize = uBuffer.remaining();
        int vSize = vBuffer.remaining();

        byte[] nv21 = new byte[ySize + uSize + vSize];
        yBuffer.get(nv21, 0, ySize);

        int chromaOffset = ySize;
        byte[] uBytes = new byte[uSize];
        byte[] vBytes = new byte[vSize];
        uBuffer.get(uBytes);
        vBuffer.get(vBytes);

        int uvPixelStride = planes[1].getPixelStride();
        int uvRowStride = planes[1].getRowStride();
        int width = imageProxy.getWidth();
        int height = imageProxy.getHeight();
        int chromaWidth = width / 2;
        int chromaHeight = height / 2;

        if (uvPixelStride == 2 && uvRowStride == width) {
            System.arraycopy(vBytes, 0, nv21, chromaOffset, vBytes.length);
            System.arraycopy(uBytes, 0, nv21, chromaOffset + vBytes.length, uBytes.length);
            return nv21;
        }

        for (int row = 0; row < chromaHeight; row++) {
            for (int col = 0; col < chromaWidth; col++) {
                int index = row * uvRowStride + col * uvPixelStride;
                nv21[chromaOffset++] = vBytes[index];
                nv21[chromaOffset++] = uBytes[index];
            }
        }
        return nv21;
    }
}
