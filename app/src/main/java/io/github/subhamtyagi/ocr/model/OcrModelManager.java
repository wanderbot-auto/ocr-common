package io.github.subhamtyagi.ocr.model;

import android.annotation.SuppressLint;
import android.content.Context;

import androidx.annotation.NonNull;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.subhamtyagi.ocr.settings.OcrSettings;
import io.github.subhamtyagi.ocr.utils.Constants;
import io.github.subhamtyagi.ocr.utils.Language;
import io.github.subhamtyagi.ocr.utils.Utils;

public class OcrModelManager implements ModelDataManager {

    public interface DownloadListener {
        void onStart();

        void onProgress(int percentage, String size);
    }

    private final File dirBest;
    private final File dirFast;
    private final File dirStandard;

    public OcrModelManager(Context context) {
        dirBest = createBaseDirectory(context, "best");
        dirFast = createBaseDirectory(context, "fast");
        dirStandard = createBaseDirectory(context, "standard");
    }

    private File createBaseDirectory(Context context, String dirName) {
        File baseDir = context.getExternalFilesDir(dirName);
        if (baseDir == null) {
            throw new IllegalStateException("Missing external files directory for " + dirName);
        }
        File tessdataDirectory = new File(baseDir, "tessdata");
        if (!tessdataDirectory.mkdirs() && !tessdataDirectory.isDirectory()) {
            throw new IllegalStateException("Unable to create tessdata directory for " + dirName);
        }
        return baseDir;
    }

    public File getBaseDirectory(String dataType) {
        switch (dataType) {
            case "best":
                return dirBest;
            case "standard":
                return dirStandard;
            default:
                return dirFast;
        }
    }

    public File getTessdataDirectory(String dataType) {
        return new File(getBaseDirectory(dataType), "tessdata");
    }

    public Set<Language> getMissingLanguages(OcrSettings settings) {
        Set<Language> missingLanguages = new LinkedHashSet<>();
        for (Language language : settings.getLanguages()) {
            if (isLanguageDataMissing(settings.getTrainingDataType(), language)) {
                missingLanguages.add(language);
            }
        }
        return missingLanguages;
    }

    public boolean isLanguageDataMissing(@NonNull String dataType, @NonNull Language language) {
        File dataFile = new File(getTessdataDirectory(dataType), String.format(Constants.LANGUAGE_CODE, language.getCode()));
        return !dataFile.exists();
    }

    public String getMissingLanguageNames(Set<Language> languages) {
        return languages.stream().map(Language::getName).collect(Collectors.joining(", "));
    }

    public boolean downloadTrainingData(String dataType, Set<Language> languages, DownloadListener listener) {
        listener.onStart();
        boolean success = true;
        for (Language language : languages) {
            success = success && downloadTrainingDataFile(dataType, language.getCode(), listener);
        }
        return success;
    }

    @SuppressLint("DefaultLocale")
    private boolean downloadTrainingDataFile(String dataType, String lang, DownloadListener listener) {
        String downloadURL = getDownloadUrl(dataType, lang);
        if (downloadURL == null) {
            return false;
        }
        try {
            URL url = new URL(downloadURL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            downloadURL = followRedirects(conn, downloadURL);
            conn = (HttpURLConnection) new URL(downloadURL).openConnection();
            conn.connect();

            int totalContentSize = conn.getContentLength();
            if (totalContentSize <= 0) {
                return false;
            }

            String size = Utils.getSize(totalContentSize);
            listener.onProgress(0, size);

            File outputFile = new File(getTessdataDirectory(dataType), String.format(Constants.LANGUAGE_CODE, lang));
            try (InputStream input = new BufferedInputStream(conn.getInputStream());
                 OutputStream output = new FileOutputStream(outputFile)) {
                byte[] data = new byte[6 * 1024];
                int downloaded = 0;
                int count;

                while ((count = input.read(data)) != -1) {
                    output.write(data, 0, count);
                    downloaded += count;
                    int percentage = (downloaded * 100) / totalContentSize;
                    listener.onProgress(percentage, size);
                }
                output.flush();
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private String getDownloadUrl(String dataType, String lang) {
        switch (dataType) {
            case "best":
                return lang.equals("akk")
                        ? Constants.TESSERACT_DATA_DOWNLOAD_URL_AKK_BEST
                        : lang.equals("eqo")
                        ? Constants.TESSERACT_DATA_DOWNLOAD_URL_EQU
                        : String.format(Constants.TESSERACT_DATA_DOWNLOAD_URL_BEST, lang);
            case "standard":
                return lang.equals("akk")
                        ? Constants.TESSERACT_DATA_DOWNLOAD_URL_AKK_STANDARD
                        : lang.equals("eqo")
                        ? Constants.TESSERACT_DATA_DOWNLOAD_URL_EQU
                        : String.format(Constants.TESSERACT_DATA_DOWNLOAD_URL_STANDARD, lang);
            default:
                return lang.equals("akk")
                        ? Constants.TESSERACT_DATA_DOWNLOAD_URL_AKK_FAST
                        : lang.equals("eqo")
                        ? Constants.TESSERACT_DATA_DOWNLOAD_URL_EQU
                        : String.format(Constants.TESSERACT_DATA_DOWNLOAD_URL_FAST, lang);
        }
    }

    private String followRedirects(HttpURLConnection conn, String downloadURL) throws IOException {
        while (true) {
            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_MOVED_PERM || responseCode == HttpURLConnection.HTTP_MOVED_TEMP) {
                String location = conn.getHeaderField("Location");
                URL base = new URL(downloadURL);
                downloadURL = new URL(base, location).toExternalForm();
                conn = (HttpURLConnection) new URL(downloadURL).openConnection();
            } else {
                break;
            }
        }
        return downloadURL;
    }
}
