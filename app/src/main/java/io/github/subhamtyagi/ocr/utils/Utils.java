package io.github.subhamtyagi.ocr.utils;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;

import androidx.annotation.NonNull;

import com.googlecode.leptonica.android.AdaptiveMap;
import com.googlecode.leptonica.android.Binarize;
import com.googlecode.leptonica.android.Convert;
import com.googlecode.leptonica.android.Enhance;
import com.googlecode.leptonica.android.Pix;
import com.googlecode.leptonica.android.ReadFile;
import com.googlecode.leptonica.android.Rotate;
import com.googlecode.leptonica.android.Skew;
import com.googlecode.leptonica.android.WriteFile;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.subhamtyagi.ocr.R;
import kotlin.Triple;

public class Utils {

    private static final String DEFAULT_LANGUAGE = "eng";

    @SuppressLint("DefaultLocale")
    public static String getSize(int size) {
        if (size < 0) {
            return "Invalid size";
        }
        if (size < 1024) {
            return size + " Bytes";
        }

        double kb = size / 1024.0;
        if (kb < 1024) {
            return String.format("%.2f KB", kb);
        }

        double mb = kb / 1024.0;
        return String.format("%.2f MB", mb);
    }

    public static Bitmap preProcessBitmap(Bitmap bitmap) {
        return preProcessBitmap(bitmap, Constants.PREPROCESSING_LEVEL_STANDARD);
    }

    public static Bitmap preProcessBitmap(Bitmap bitmap, int preprocessingLevel) {
        if (preprocessingLevel == Constants.PREPROCESSING_LEVEL_OFF) {
            return bitmap;
        }
        Pix pix = preparePix(bitmap);
        pix = AdaptiveMap.pixContrastNorm(pix);
        if (preprocessingLevel >= Constants.PREPROCESSING_LEVEL_STANDARD) {
            pix = Enhance.unsharpMasking(pix);
        }
        if (preprocessingLevel >= Constants.PREPROCESSING_LEVEL_STRONG) {
            pix = AdaptiveMap.pixContrastNorm(pix);
        }
        if (preprocessingLevel >= Constants.PREPROCESSING_LEVEL_STANDARD) {
            pix = Binarize.otsuAdaptiveThreshold(pix);
        }
        pix = rotateToCorrectSkew(pix);
        return WriteFile.writeBitmap(pix);
    }

    private static Pix preparePix(Bitmap bitmap) {
        return Convert.convertTo8(ReadFile.readBitmap(bitmap.copy(Bitmap.Config.ARGB_8888, true)));
    }

    private static Pix rotateToCorrectSkew(Pix pix) {
        float skewAngle = Skew.findSkew(pix);
        return Rotate.rotate(pix, skewAngle);
    }

    public static boolean isPreProcessImage() {
        return getPreprocessingLevel() != Constants.PREPROCESSING_LEVEL_OFF;
    }

    public static int getPreprocessingLevel() {
        if (SpUtil.getInstance().contains(Constants.KEY_PREPROCESSING_LEVEL)) {
            return parseIntPreference(Constants.KEY_PREPROCESSING_LEVEL, Constants.PREPROCESSING_LEVEL_STANDARD);
        }
        return SpUtil.getInstance().getBoolean(Constants.KEY_GRAYSCALE_IMAGE_OCR, true)
                ? Constants.PREPROCESSING_LEVEL_STANDARD
                : Constants.PREPROCESSING_LEVEL_OFF;
    }

    public static long getLiveModeIntervalMs() {
        return parseLongPreference(Constants.KEY_LIVE_MODE_INTERVAL_MS, 600L);
    }

    public static boolean isLiveOverlayVisibleByDefault() {
        return SpUtil.getInstance().getBoolean(Constants.KEY_LIVE_OVERLAY_VISIBLE, true);
    }

    public static boolean isWifiOnlyAutoDownloadEnabled() {
        return SpUtil.getInstance().getBoolean(Constants.KEY_WIFI_ONLY_AUTO_DOWNLOAD, false);
    }

    public static boolean shouldUseLastLanguageCombination() {
        return SpUtil.getInstance().getBoolean(Constants.KEY_USE_LAST_LANGUAGE_COMBINATION, false);
    }

    public static boolean shouldAutoStartLiveOcr() {
        return SpUtil.getInstance().getBoolean(Constants.KEY_LIVE_OCR_AUTO_START, true);
    }

    public static @NonNull Set<Language> getTrainingDataLanguages(Context context) {
        return allLangs(context, getSelectedLanguageCodes(context));
    }

    public static @NonNull Set<Language> getStartupLanguages(Context context) {
        Set<String> selectedCodes = getSelectedLanguageCodes(context);
        if (!shouldUseLastLanguageCombination()) {
            return allLangs(context, selectedCodes);
        }
        Set<String> lastUsedCodes = SpUtil.getInstance().getStringSet(Constants.KEY_LAST_USED_LANGUAGE_1, Collections.emptySet());
        return allLangs(context, lastUsedCodes.isEmpty() ? selectedCodes : lastUsedCodes);
    }

    public static String getSelectedLanguagesLabel(Context context, Set<String> codes) {
        return allLangs(context, codes).stream()
                .map(Language::getName)
                .sorted()
                .collect(Collectors.joining(", "));
    }

    private static Set<String> getSelectedLanguageCodes(Context context) {
        return allLangs(context, SpUtil.getInstance().getStringSet(
                context.getString(R.string.key_language_for_tesseract_multi),
                Collections.singleton(DEFAULT_LANGUAGE))).stream()
                .map(Language::getCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static Triple<Set<Language>, Set<Language>, Set<Language>> getLast3UsedLanguage(Context context) {
        return new Triple<>(
                allLangs(context, SpUtil.getInstance().getStringSet(Constants.KEY_LAST_USED_LANGUAGE_1, getSelectedLanguageCodes(context))),
                allLangs(context, SpUtil.getInstance().getStringSet(Constants.KEY_LAST_USED_LANGUAGE_2, Collections.singleton("hin"))),
                allLangs(context, SpUtil.getInstance().getStringSet(Constants.KEY_LAST_USED_LANGUAGE_3, Collections.singleton("deu")))
        );
    }

    private static Set<Language> allLangs(Context context, Set<String> codes) {
        return codes.stream().map(code -> new Language(context, code)).collect(Collectors.toSet());
    }

    public static void setLastUsedLanguage(Context context, Set<Language> lastUsedLanguage) {
        Set<String> lastCodes = lastUsedLanguage.stream()
                .map(Language::getCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Set<String> lastCodes1 = SpUtil.getInstance().getStringSet(Constants.KEY_LAST_USED_LANGUAGE_1, Collections.emptySet());
        Set<String> lastCodes2 = SpUtil.getInstance().getStringSet(Constants.KEY_LAST_USED_LANGUAGE_2, Collections.emptySet());
        if (lastCodes.equals(lastCodes1)) {
            return;
        }
        if (lastCodes.equals(lastCodes2)) {
            SpUtil.getInstance().putStringSet(Constants.KEY_LAST_USED_LANGUAGE_2, lastCodes1);
            SpUtil.getInstance().putStringSet(Constants.KEY_LAST_USED_LANGUAGE_1, lastCodes);
        } else {
            SpUtil.getInstance().putStringSet(Constants.KEY_LAST_USED_LANGUAGE_3, lastCodes2);
            SpUtil.getInstance().putStringSet(Constants.KEY_LAST_USED_LANGUAGE_2, lastCodes1);
            SpUtil.getInstance().putStringSet(Constants.KEY_LAST_USED_LANGUAGE_1, lastCodes);
        }
    }

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network nw = connectivityManager.getActiveNetwork();
            if (nw == null) {
                return false;
            }
            NetworkCapabilities actNw = connectivityManager.getNetworkCapabilities(nw);
            return actNw != null && (actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                    || actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                    || actNw.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH));
        } else {
            NetworkInfo nwInfo = connectivityManager.getActiveNetworkInfo();
            return nwInfo != null && nwInfo.isConnected();
        }
    }

    public static boolean isNetworkAvailable(Application application) {
        return isNetworkAvailable((Context) application);
    }

    public static boolean isWifiConnected(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network activeNetwork = connectivityManager.getActiveNetwork();
            if (activeNetwork == null) {
                return false;
            }
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(activeNetwork);
            return capabilities != null && capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        }
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        return networkInfo != null
                && networkInfo.isConnected()
                && networkInfo.getType() == ConnectivityManager.TYPE_WIFI;
    }

    private static int parseIntPreference(String key, int defaultValue) {
        try {
            return Integer.parseInt(SpUtil.getInstance().getString(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private static long parseLongPreference(String key, long defaultValue) {
        try {
            return Long.parseLong(SpUtil.getInstance().getString(key, String.valueOf(defaultValue)));
        } catch (ClassCastException ignored) {
            return SpUtil.getInstance().getLong(key, (int) defaultValue);
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }
}
