package io.github.subhamtyagi.ocr;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Set;

import androidx.camera.view.PreviewView;
import io.github.subhamtyagi.ocr.camera.CameraFrameSource;
import io.github.subhamtyagi.ocr.flow.LiveOcrEffect;
import io.github.subhamtyagi.ocr.flow.LiveOcrState;
import io.github.subhamtyagi.ocr.flow.LiveOcrViewModel;
import io.github.subhamtyagi.ocr.flow.LiveOcrViewModelFactory;
import io.github.subhamtyagi.ocr.flow.UiEvent;
import io.github.subhamtyagi.ocr.image.ImagePipeline;
import io.github.subhamtyagi.ocr.model.OcrModelManager;
import io.github.subhamtyagi.ocr.ocr.OcrService;
import io.github.subhamtyagi.ocr.overlay.OcrOverlayView;
import io.github.subhamtyagi.ocr.realtime.FrameProcessingPolicy;
import io.github.subhamtyagi.ocr.realtime.LiveOcrSnapshot;
import io.github.subhamtyagi.ocr.realtime.RealtimeFramePayload;
import io.github.subhamtyagi.ocr.realtime.RealtimeOcrScheduler;
import io.github.subhamtyagi.ocr.settings.OcrSettingsManager;
import io.github.subhamtyagi.ocr.utils.Language;
import io.github.subhamtyagi.ocr.utils.SpUtil;

public class LiveOcrActivity extends AppCompatActivity {

    private PreviewView previewView;
    private OcrOverlayView overlayView;
    private TextView languageView;
    private TextView statusView;
    private TextView startModeHintView;
    private LinearLayout downloadLayout;
    private LinearProgressIndicator downloadProgress;
    private TextView downloadMessage;
    private LinearProgressIndicator analyzingIndicator;
    private MaterialButton pauseButton;
    private MaterialButton overlayButton;

    private LiveOcrViewModel viewModel;
    private CameraFrameSource cameraFrameSource;
    private RealtimeOcrScheduler<LiveOcrSnapshot> scheduler;
    private boolean cameraStarted;
    private AlertDialog dialog;

    private final ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> viewModel.onCameraPermissionResult(granted)
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_ocr);
        setTitle(R.string.live_ocr_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SpUtil.getInstance().init(this);
        bindViews();
        createFlowComponents();
        bindActions();
        observeViewModel();
        viewModel.start(hasCameraPermission());
    }

    private void bindViews() {
        previewView = findViewById(R.id.live_preview);
        overlayView = findViewById(R.id.live_overlay);
        languageView = findViewById(R.id.live_language_value);
        statusView = findViewById(R.id.live_status_message);
        startModeHintView = findViewById(R.id.live_start_mode_hint);
        downloadLayout = findViewById(R.id.live_download_layout);
        downloadProgress = findViewById(R.id.live_download_progress);
        downloadMessage = findViewById(R.id.live_download_message);
        analyzingIndicator = findViewById(R.id.live_analyzing_indicator);
        pauseButton = findViewById(R.id.live_pause_button);
        overlayButton = findViewById(R.id.live_overlay_button);
        previewView.setScaleType(PreviewView.ScaleType.FIT_CENTER);
    }

    private void createFlowComponents() {
        ImagePipeline imagePipeline = new ImagePipeline();
        OcrSettingsManager settingsManager = new OcrSettingsManager();
        OcrModelManager modelManager = new OcrModelManager(this);
        OcrService ocrService = new OcrService(modelManager, null);
        LiveOcrViewModelFactory factory = new LiveOcrViewModelFactory(getApplication(), settingsManager, modelManager, ocrService, imagePipeline);
        viewModel = new ViewModelProvider(this, factory).get(LiveOcrViewModel.class);
    }

    private void bindActions() {
        pauseButton.setOnClickListener(v -> viewModel.onPauseToggled());
        overlayButton.setOnClickListener(v -> viewModel.onOverlayToggled());
    }

    private void observeViewModel() {
        viewModel.getViewState().observe(this, this::render);
        viewModel.getEffects().observe(this, event -> {
            if (event == null) {
                return;
            }
            LiveOcrEffect effect = event.getContentIfNotHandled();
            if (effect != null) {
                handleEffect(effect);
            }
        });
    }

    private void render(LiveOcrState state) {
        languageView.setText(state.getLanguageLabel());
        statusView.setText(state.getStatusMessage());
        boolean showStartModeHint = state.isOcrReady() && !state.isPermissionRequired();
        startModeHintView.setVisibility(showStartModeHint ? View.VISIBLE : View.GONE);
        if (showStartModeHint) {
            startModeHintView.setText(state.isAutoStartEnabledByDefault()
                    ? R.string.live_ocr_start_mode_hint_auto
                    : R.string.live_ocr_start_mode_hint_paused);
        }
        downloadLayout.setVisibility(state.isDownloadVisible() ? View.VISIBLE : View.GONE);
        downloadProgress.setProgress(state.getDownloadProgress());
        downloadMessage.setText(state.getDownloadMessage());
        analyzingIndicator.setVisibility(state.isAnalyzing() ? View.VISIBLE : View.GONE);
        pauseButton.setText(state.isPaused() ? R.string.live_ocr_resume : R.string.live_ocr_pause);
        overlayButton.setText(state.isOverlayVisible() ? R.string.live_ocr_hide_overlay : R.string.live_ocr_show_overlay);
        overlayView.setVisibility(state.isOverlayVisible() ? View.VISIBLE : View.INVISIBLE);
        if (state.isOverlayVisible()) {
            overlayView.setOverlayItems(state.getOverlayItems(), state.getSourceWidth(), state.getSourceHeight());
        } else {
            overlayView.clear();
        }
        if (scheduler != null) {
            scheduler.setPaused(!state.canStartCamera() || state.isPaused());
        }
        if (state.canStartCamera() && !cameraStarted) {
            startCamera();
        }
    }

    private void handleEffect(LiveOcrEffect effect) {
        if (effect instanceof LiveOcrEffect.RequestCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        } else if (effect instanceof LiveOcrEffect.ShowDownloadPrompt) {
            LiveOcrEffect.ShowDownloadPrompt prompt = (LiveOcrEffect.ShowDownloadPrompt) effect;
            showDownloadPrompt(prompt.getMissingLanguages(), prompt.getMessage());
        } else if (effect instanceof LiveOcrEffect.ShowMessage) {
            Toast.makeText(this, ((LiveOcrEffect.ShowMessage) effect).getMessage(), Toast.LENGTH_SHORT).show();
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
                    viewModel.onDownloadConfirmed(missingLanguages);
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

    private void startCamera() {
        cameraStarted = true;
        cameraFrameSource = new CameraFrameSource(this);
        scheduler = new RealtimeOcrScheduler<>(
                new FrameProcessingPolicy(viewModel.getFrameIntervalMs()),
                payload -> viewModel.getLiveOcrUseCase().recognize(payload.getBitmap()),
                new RealtimeOcrScheduler.Listener<LiveOcrSnapshot>() {
                    @Override
                    public void onAnalysisStarted(long frameId) {
                        viewModel.onFrameAnalysisStarted();
                    }

                    @Override
                    public void onAnalysisCompleted(RealtimeFramePayload payload, LiveOcrSnapshot result) {
                        viewModel.onFrameAnalysisCompleted(result);
                    }

                    @Override
                    public void onAnalysisFailed(RealtimeFramePayload payload, Throwable throwable) {
                        viewModel.onFrameAnalysisFailed(throwable);
                    }
                }
        );
        scheduler.setPaused(!viewModel.canAnalyzeFrames());
        cameraFrameSource.start(this, previewView, () -> viewModel.canAnalyzeFrames(), scheduler, new CameraFrameSource.Listener() {
            @Override
            public void onCameraStarted() {
                viewModel.onCameraStarted();
            }

            @Override
            public void onCameraError(Throwable throwable) {
                cameraStarted = false;
                viewModel.onCameraError(throwable);
            }
        });
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
        if (scheduler != null) {
            scheduler.shutdown();
            scheduler = null;
        }
        if (cameraFrameSource != null) {
            cameraFrameSource.stop();
            cameraFrameSource = null;
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
