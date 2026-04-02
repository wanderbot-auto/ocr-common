package io.github.subhamtyagi.ocr.image;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.IOException;

import io.github.subhamtyagi.ocr.utils.Constants;
import io.github.subhamtyagi.ocr.utils.Utils;

public class ImagePipeline {

    private static final String TAG = "ImagePipeline";

    @Nullable
    public Bitmap loadBitmap(Context context, Uri imageUri) {
        try {
            return MediaStore.Images.Media.getBitmap(context.getContentResolver(), imageUri);
        } catch (IOException e) {
            Log.e(TAG, "loadBitmap: " + e.getLocalizedMessage());
            return null;
        }
    }

    public Bitmap prepareForRecognition(Bitmap bitmap, boolean shouldPreprocess) {
        return prepareForRecognition(bitmap, shouldPreprocess
                ? Constants.PREPROCESSING_LEVEL_STANDARD
                : Constants.PREPROCESSING_LEVEL_OFF);
    }

    public Bitmap prepareForRecognition(Bitmap bitmap, int preprocessingLevel) {
        return Utils.preProcessBitmap(bitmap, preprocessingLevel);
    }
}
