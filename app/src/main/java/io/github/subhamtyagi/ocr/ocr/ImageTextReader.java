package io.github.subhamtyagi.ocr.ocr;

import android.graphics.Bitmap;

import com.googlecode.tesseract.android.ResultIterator;
import com.googlecode.tesseract.android.TessBaseAPI;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.subhamtyagi.ocr.utils.Constants;
import io.github.subhamtyagi.ocr.utils.Language;

/**
 * This class converts an image to text and returns OCR text plus geometry.
 */
public class ImageTextReader {

    public static final String TAG = "ImageTextReader";
    private boolean success;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    private static volatile TessBaseAPI api;

    public static ImageTextReader getInstance(String path,
                                              Set<Language> languages,
                                              int pageSegMode,
                                              Map<String, String> parameters,
                                              boolean isParameterSet,
                                              TessBaseAPI.ProgressNotifier progressNotifier) {
        try {
            ImageTextReader imageTextReader = new ImageTextReader();
            api = new TessBaseAPI(progressNotifier);
            boolean initialized = api.init(path, languages
                    .stream()
                    .map(Language::getCode)
                    .collect(Collectors.joining("+")));
            api.setPageSegMode(pageSegMode);
            imageTextReader.setSuccess(initialized);
            if (isParameterSet) {
                for (Map.Entry<String, String> entry : parameters.entrySet()) {
                    String key = entry.getKey();
                    if (!Constants.KEY_OCR_PSM_MODE.equals(key)) {
                        api.setVariable(key, entry.getValue());
                    }
                }
            }
            return imageTextReader;
        } catch (Exception e) {
            return null;
        }
    }

    public OcrRecognitionResult recognize(Bitmap bitmap) {
        api.setImage(bitmap);
        try {
            String textOnImage = api.getUTF8Text();
            List<OcrTextBlock> blocks = parseBlocks(api.getResultIterator());
            if (textOnImage == null || textOnImage.trim().isEmpty()) {
                return new OcrRecognitionResult(
                        "Scan Failed: Couldn't read the image\nProblem may be related to Tesseract or no Text on Image!",
                        api.meanConfidence(),
                        blocks
                );
            }
            return new OcrRecognitionResult(textOnImage.trim(), api.meanConfidence(), blocks);
        } catch (Exception e) {
            return new OcrRecognitionResult(
                    "Scan Failed: WTF: Must be reported to developer!",
                    0,
                    Collections.<OcrTextBlock>emptyList()
            );
        }
    }

    private List<OcrTextBlock> parseBlocks(ResultIterator iterator) {
        try {
            return OcrResultParser.parse(iterator);
        } catch (Exception ignored) {
            if (iterator != null) {
                iterator.delete();
            }
            return Collections.emptyList();
        }
    }

    public void stop() {
        api.stop();
    }

    public int getAccuracy() {
        return api.meanConfidence();
    }

    public void tearDownEverything() {
        api.recycle();
    }

    public void clearPreviousImage() {
        api.clear();
    }
}
