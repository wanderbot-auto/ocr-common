package io.github.subhamtyagi.ocr;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.ListPreference;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.PreferenceFragmentCompat;

import java.util.Collections;
import java.util.Set;

import io.github.subhamtyagi.ocr.utils.Utils;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_activity);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.settings, new SettingsFragment())
                .commit();
    }

    public static class SettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.main_preferences, rootKey);
            bindSummaries();
        }

        private void bindSummaries() {
            MultiSelectListPreference languagePreference = findPreference(getString(R.string.key_language_for_tesseract_multi));
            if (languagePreference != null) {
                languagePreference.setSummaryProvider(preference -> {
                    Set<String> values = ((MultiSelectListPreference) preference).getValues();
                    if (values == null || values.isEmpty()) {
                        values = Collections.singleton("eng");
                    }
                    return Utils.getSelectedLanguagesLabel(requireContext(), values);
                });
            }

            bindSimpleSummary(getString(R.string.key_live_mode_interval_ms));
            bindSimpleSummary(getString(R.string.key_preprocessing_level));
        }

        private void bindSimpleSummary(String key) {
            ListPreference preference = findPreference(key);
            if (preference != null) {
                preference.setSummaryProvider(ListPreference.SimpleSummaryProvider.getInstance());
            }
        }
    }
}
