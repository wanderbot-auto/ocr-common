package io.github.subhamtyagi.ocr.input;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.theartofdev.edmodo.cropper.CropImage;
import com.theartofdev.edmodo.cropper.CropImageView;

public class ImageSourceCoordinator {

    public void startImageSelection(AppCompatActivity activity) {
        CropImage.activity()
                .setGuidelines(CropImageView.Guidelines.ON)
                .start(activity);
    }

    @Nullable
    public Uri getCroppedImageUri(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode != CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE || resultCode != Activity.RESULT_OK) {
            return null;
        }
        CropImage.ActivityResult result = CropImage.getActivityResult(data);
        return result != null ? result.getUri() : null;
    }
}
