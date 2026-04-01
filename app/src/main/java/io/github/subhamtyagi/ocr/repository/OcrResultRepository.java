package io.github.subhamtyagi.ocr.repository;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import io.github.subhamtyagi.ocr.utils.Utils;

public class OcrResultRepository {

    private static final String TAG = "OcrResultRepository";
    private static final String LAST_IMAGE_FILE = "last_file.jpeg";

    public void saveLastImage(Context context, Bitmap bitmap) {
        try (FileOutputStream fileOutputStream = context.openFileOutput(LAST_IMAGE_FILE, Context.MODE_PRIVATE)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 30, fileOutputStream);
        } catch (IOException e) {
            Log.e(TAG, "saveLastImage: " + e.getLocalizedMessage());
        }
    }

    @Nullable
    public Bitmap loadLastImage(Context context) {
        try (FileInputStream fileInputStream = context.openFileInput(LAST_IMAGE_FILE)) {
            return BitmapFactory.decodeStream(fileInputStream);
        } catch (IOException e) {
            Log.e(TAG, "loadLastImage: " + e.getLocalizedMessage());
            return null;
        }
    }

    public void saveLastText(String text) {
        Utils.putLastUsedText(text);
    }

    public String loadLastText() {
        return Utils.getLastUsedText();
    }
}
