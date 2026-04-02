package io.github.subhamtyagi.ocr.utils;

/**
 * Various constant: Self explanatory
 */
public class Constants {


    /***
     *TRAINING DATA URL TEMPLATES for downloading
     */
    public static final String TESSERACT_DATA_DOWNLOAD_URL_FAST = "https://github.com/tesseract-ocr/tessdata_fast/raw/4.0.0/%s.traineddata";

    public static final String TESSERACT_DATA_DOWNLOAD_URL_EQU = "https://github.com/tesseract-ocr/tessdata/raw/3.04.00/equ.traineddata";

    public static final String TESSERACT_DATA_DOWNLOAD_URL_AKK_FAST = "https://github.com/tesseract-ocr/tessdata_contrib/raw/main/akk/fast/akk.traineddata";

    public static final String LANGUAGE_CODE = "%s.traineddata";

    public static final String KEY_GRAYSCALE_IMAGE_OCR = "grayscale_image_ocr";

    public static final String KEY_LAST_USED_LANGUAGE_1 = "key_language_1";
    public static final String KEY_LAST_USED_LANGUAGE_2 = "key_language_2";
    public static final String KEY_LAST_USED_LANGUAGE_3 = "key_language_3";
    public static final String KEY_LIVE_MODE_INTERVAL_MS = "live_mode_interval_ms";
    public static final String KEY_LIVE_OVERLAY_VISIBLE = "live_overlay_visible";
    public static final String KEY_WIFI_ONLY_AUTO_DOWNLOAD = "wifi_only_auto_download";
    public static final String KEY_USE_LAST_LANGUAGE_COMBINATION = "use_last_language_combination";
    public static final String KEY_PREPROCESSING_LEVEL = "preprocessing_level";
    public static final String KEY_LIVE_OCR_AUTO_START = "live_ocr_auto_start";

    public static final int PREPROCESSING_LEVEL_OFF = 0;
    public static final int PREPROCESSING_LEVEL_LIGHT = 1;
    public static final int PREPROCESSING_LEVEL_STANDARD = 2;
    public static final int PREPROCESSING_LEVEL_STRONG = 3;
}
