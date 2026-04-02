package io.github.subhamtyagi.ocr;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Set;

import io.github.subhamtyagi.ocr.flow.AndroidMainFlowRuntime;
import io.github.subhamtyagi.ocr.flow.MainEffect;
import io.github.subhamtyagi.ocr.flow.MainFlowUseCase;
import io.github.subhamtyagi.ocr.flow.MainViewModel;
import io.github.subhamtyagi.ocr.flow.MainViewModelFactory;
import io.github.subhamtyagi.ocr.flow.MainViewState;
import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.input.ImageSourceCoordinator;
import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.ocr.OcrService;
import io.github.subhamtyagi.ocr.repository.OcrResultRepository;
import io.github.subhamtyagi.ocr.settings.OcrSettingsManager;
import io.github.subhamtyagi.ocr.utils.Language;
import io.github.subhamtyagi.ocr.utils.SpUtil;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SETTINGS = 797;

    private AlertDialog dialog;
    private ImageView imageView;
    private LinearProgressIndicator progressIndicator;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView languageName;
    private LinearProgressIndicator progressBar;
    private TextView progressMessage;
    private LinearLayout downloadLayout;

    private ImageSourceCoordinator imageSourceCoordinator;
    private MainViewModel mainViewModel;
    private MainViewState lastRenderedState = MainViewState.builder().build();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SpUtil.getInstance().init(this);
        bindViews();
        createFlowComponents();
        initViews();
        observeViewModel();
        mainViewModel.start();
    }

    private void bindViews() {
        imageView = findViewById(R.id.source_image);
        progressIndicator = findViewById(R.id.progress_indicator);
        swipeRefreshLayout = findViewById(R.id.swipe_to_refresh);
        FloatingActionButton floatingActionButton = findViewById(R.id.btn_scan);
        floatingActionButton.setOnClickListener(v -> mainViewModel.onScanRequested());
        languageName = findViewById(R.id.language_name1);
        progressBar = findViewById(R.id.progress_bar);
        progressMessage = findViewById(R.id.progress_message);
        downloadLayout = findViewById(R.id.download_layout);
    }

    private void createFlowComponents() {
        imageSourceCoordinator = new ImageSourceCoordinator();
        ImagePipeline imagePipeline = new ImagePipeline();
        OcrSettingsManager settingsManager = new OcrSettingsManager();
        OcrResultRepository resultRepository = new OcrResultRepository();
        OcrModelManager modelManager = new OcrModelManager(this);
        AndroidMainFlowRuntime runtime = new AndroidMainFlowRuntime(this, imagePipeline, settingsManager, resultRepository);
        OcrService ocrService = new OcrService(modelManager, null);
        MainFlowUseCase useCase = new MainFlowUseCase(runtime, imagePipeline, modelManager, ocrService);
        MainViewModelFactory factory = new MainViewModelFactory(useCase);
        mainViewModel = new ViewModelProvider(this, factory).get(MainViewModel.class);
    }

    private void initViews() {
        swipeRefreshLayout.setOnRefreshListener(() -> {
            mainViewModel.onRetryRequested(getDisplayedBitmap());
            swipeRefreshLayout.setRefreshing(false);
        });
    }

    private void observeViewModel() {
        mainViewModel.getViewState().observe(this, state -> {
            if (state != null) {
                render(state);
            }
        });
        mainViewModel.getEffects().observe(this, event -> {
            if (event == null) {
                return;
            }
            MainEffect effect = event.getContentIfNotHandled();
            if (effect != null) {
                handleEffect(effect);
            }
        });
    }

    @Nullable
    private Bitmap getDisplayedBitmap() {
        Drawable drawable = imageView.getDrawable();
        if (!(drawable instanceof BitmapDrawable)) {
            return null;
        }
        return ((BitmapDrawable) drawable).getBitmap();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_SETTINGS) {
            mainViewModel.reloadSettings();
            return;
        }
        Uri imageUri = imageSourceCoordinator.getCroppedImageUri(requestCode, resultCode, data);
        if (imageUri != null) {
            mainViewModel.onImageSelected(imageUri);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(final Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        menu.findItem(R.id.action_history).setVisible(lastRenderedState.isHistoryVisible());
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            startActivityForResult(new Intent(this, SettingsActivity.class), REQUEST_CODE_SETTINGS);
        } else if (id == R.id.action_live_ocr) {
            startActivity(new Intent(this, LiveOcrActivity.class));
        } else if (id == R.id.action_history) {
            showOCRResult(mainViewModel.getLastText());
        }
        return super.onOptionsItemSelected(item);
    }

    private void render(MainViewState state) {
        languageName.setText(state.getLanguageLabel());
        downloadLayout.setVisibility(state.isDownloadVisible() ? View.VISIBLE : View.GONE);
        progressBar.setVisibility(state.isDownloadVisible() ? View.VISIBLE : View.GONE);
        progressBar.setProgress(state.getDownloadProgress());
        progressMessage.setText(state.getDownloadMessage());

        if (state.getDisplayedImage() != null && state.getDisplayedImage() != lastRenderedState.getDisplayedImage()) {
            imageView.setImageBitmap(state.getDisplayedImage());
        }

        progressIndicator.setProgress(state.getRecognitionProgress());
        if (state.isRecognitionRunning() != lastRenderedState.isRecognitionRunning()) {
            progressIndicator.setVisibility(state.isRecognitionRunning() ? View.VISIBLE : View.GONE);
            imageView.animate().alpha(state.isRecognitionRunning() ? 0.2f : 1f).setDuration(450).start();
        } else if (!state.isRecognitionRunning()) {
            progressIndicator.setVisibility(View.GONE);
        }

        lastRenderedState = state;
        invalidateOptionsMenu();
    }

    private void handleEffect(MainEffect effect) {
        if (effect instanceof MainEffect.RequestImageSelection) {
            imageSourceCoordinator.startImageSelection(this);
        } else if (effect instanceof MainEffect.ShowDownloadPrompt) {
            MainEffect.ShowDownloadPrompt downloadPrompt = (MainEffect.ShowDownloadPrompt) effect;
            showDownloadPrompt(downloadPrompt.getMissingLanguages(), downloadPrompt.getMessage());
        } else if (effect instanceof MainEffect.ShowMessage) {
            Toast.makeText(this, ((MainEffect.ShowMessage) effect).getMessage(), Toast.LENGTH_SHORT).show();
        } else if (effect instanceof MainEffect.ShowOcrResult) {
            showOCRResult(((MainEffect.ShowOcrResult) effect).getText());
        }
    }

    private void showDownloadPrompt(Set<Language> missingLanguages, String message) {
        if (dialog != null) {
            dialog.dismiss();
        }
        dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.training_data_missing)
                .setCancelable(false)
                .setMessage(message)
                .setPositiveButton(R.string.yes, (unused, which) -> {
                    if (dialog != null) {
                        dialog.dismiss();
                        dialog = null;
                    }
                    mainViewModel.onDownloadConfirmed(missingLanguages);
                })
                .setNegativeButton(R.string.no, (unused, which) -> {
                    if (dialog != null) {
                        dialog.dismiss();
                        dialog = null;
                    }
                })
                .create();
        dialog.show();
    }

    private void showOCRResult(String text) {
        if (getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
            BottomSheetResultsFragment bottomSheetResultsFragment = BottomSheetResultsFragment.newInstance(text);
            bottomSheetResultsFragment.show(getSupportFragmentManager(), "bottomSheetResultsFragment");
        }
    }
}
