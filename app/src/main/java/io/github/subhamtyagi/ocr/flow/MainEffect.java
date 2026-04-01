package io.github.subhamtyagi.ocr.flow;

import java.util.Set;

import io.github.subhamtyagi.ocr.utils.Language;

public abstract class MainEffect {

    public static final class RequestImageSelection extends MainEffect {
    }

    public static final class ShowDownloadPrompt extends MainEffect {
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

    public static final class ShowMessage extends MainEffect {
        private final String message;

        public ShowMessage(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    public static final class ShowOcrResult extends MainEffect {
        private final String text;

        public ShowOcrResult(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }
}
