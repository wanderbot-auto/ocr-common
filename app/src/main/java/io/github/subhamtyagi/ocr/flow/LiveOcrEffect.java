package io.github.subhamtyagi.ocr.flow;

import java.util.Set;

import io.github.subhamtyagi.ocr.utils.Language;

public abstract class LiveOcrEffect {

    public static class RequestCameraPermission extends LiveOcrEffect {
    }

    public static class ShowDownloadPrompt extends LiveOcrEffect {
        private final Set<Language> missingLanguages;
        private final String message;

        public ShowDownloadPrompt(Set<Language> missingLanguages, String message) {
            this.missingLanguages = missingLanguages;
            this.message = message;
        }

        public Set<Language> getMissingLanguages() {
            return missingLanguages;
        }

        public String getMessage() {
            return message;
        }
    }

    public static class ShowMessage extends LiveOcrEffect {
        private final String message;

        public ShowMessage(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}
