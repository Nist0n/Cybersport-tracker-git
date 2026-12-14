package ru.mirea.pavlovve.cybersporttracker.presentation.logos;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

import ru.mirea.pavlovve.cybersporttracker.R;
import ru.mirea.pavlovve.cybersporttracker.domain.models.LogoMatch;
import ru.mirea.pavlovve.cybersporttracker.domain.models.LogoRecognitionResult;
import ru.mirea.pavlovve.cybersporttracker.presentation.AppContainer;

/**
 * Экран распознавания логотипов команд.
 *
 * <p>Изображение выбирается из галереи, делается камерой или берётся из
 * встроенных примеров. Инференс выполняется в фоновом потоке ViewModel с
 * помощью TensorFlow Lite модели MobileNetV3-Small.</p>
 */
public class LogosFragment extends Fragment {

    private static final String STATE_PHOTO_URI = "pending_photo_uri";

    private LogosViewModel viewModel;

    private ImageView preview;
    private TextView hint;
    private MaterialButton recognizeButton;
    private CircularProgressIndicator progress;
    private MaterialCardView resultCard;
    private TextView resultStatus;
    private TextView resultTeam;
    private LinearProgressIndicator confidenceBar;
    private TextView resultConfidence;
    private TextView resultTop;
    private TextView resultModel;

    private Uri pendingPhotoUri;
    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString(STATE_PHOTO_URI);
            if (saved != null) {
                pendingPhotoUri = Uri.parse(saved);
            }
        }

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        showImage(uri);
                    }
                });

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && pendingPhotoUri != null) {
                        showImage(pendingPhotoUri);
                    }
                    pendingPhotoUri = null;
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_logos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AppContainer container = AppContainer.get(requireContext());
        viewModel = new ViewModelProvider(this, new LogosViewModelFactory(container))
                .get(LogosViewModel.class);

        preview = view.findViewById(R.id.imageLogoPreview);
        hint = view.findViewById(R.id.textLogoHint);
        recognizeButton = view.findViewById(R.id.buttonRecognize);
        progress = view.findViewById(R.id.progressLogos);
        resultCard = view.findViewById(R.id.cardLogoResult);
        resultStatus = view.findViewById(R.id.textResultStatus);
        resultTeam = view.findViewById(R.id.textResultTeam);
        confidenceBar = view.findViewById(R.id.progressConfidence);
        resultConfidence = view.findViewById(R.id.textResultConfidence);
        resultTop = view.findViewById(R.id.textResultTop);
        resultModel = view.findViewById(R.id.textResultModel);

        view.findViewById(R.id.buttonPickGallery).setOnClickListener(v ->
                galleryLauncher.launch("image/*"));
        view.findViewById(R.id.buttonTakePhoto).setOnClickListener(v -> openCamera());
        recognizeButton.setOnClickListener(v -> viewModel.recognize());

        bindSample(view.findViewById(R.id.sampleNavi), R.drawable.logo_navi);
        bindSample(view.findViewById(R.id.sampleG2), R.drawable.logo_g2);
        bindSample(view.findViewById(R.id.sampleFaze), R.drawable.logo_faze);
        bindSample(view.findViewById(R.id.sampleSpirit), R.drawable.logo_spirit);
        bindSample(view.findViewById(R.id.sampleVitality), R.drawable.logo_vitality);

        String current = viewModel.getState().getValue() == null
                ? null
                : viewModel.getState().getValue().getImageUri();
        if (current != null) {
            preview.setImageURI(Uri.parse(current));
            hint.setText(R.string.logos_selected);
            recognizeButton.setEnabled(true);
        }

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
    }

    private void bindSample(ImageView view, int drawableRes) {
        view.setOnClickListener(v -> {
            Uri uri = Uri.parse("android.resource://" + requireContext().getPackageName()
                    + "/" + drawableRes);
            showImage(uri);
        });
    }

    private void openCamera() {
        try {
            File dir = new File(requireContext().getCacheDir(), "images");
            if (!dir.exists() && !dir.mkdirs()) {
                throw new IOException("Не удалось создать каталог для фото");
            }
            File file = File.createTempFile("logo_", ".jpg", dir);
            pendingPhotoUri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", file);
            cameraLauncher.launch(pendingPhotoUri);
        } catch (IOException e) {
            hint.setText(getString(R.string.logos_camera_error, e.getMessage()));
        }
    }

    private void showImage(Uri uri) {
        preview.setImageURI(null);
        preview.setImageURI(uri);
        hint.setText(R.string.logos_selected);
        recognizeButton.setEnabled(true);
        resultCard.setVisibility(View.GONE);
        viewModel.selectImage(uri.toString());
    }

    private void render(LogosUiState state) {
        boolean processing = state.isProcessing();
        progress.setVisibility(processing ? View.VISIBLE : View.GONE);
        recognizeButton.setEnabled(!processing && state.getImageUri() != null);

        LogoRecognitionResult result = state.getResult();
        if (result == null) {
            resultCard.setVisibility(View.GONE);
            return;
        }
        resultCard.setVisibility(View.VISIBLE);

        if (result.hasError()) {
            resultStatus.setText(R.string.logos_error_title);
            resultTeam.setText(R.string.logos_error_value);
            confidenceBar.setProgress(0);
            resultConfidence.setText(result.getError());
            resultTop.setText("");
            resultModel.setText(getString(R.string.logos_model_line, viewModel.getModelName(), 0L));
            return;
        }

        if (result.isRecognized()) {
            resultStatus.setText(R.string.logos_result_recognized);
            resultTeam.setText(result.getTeamName());
            int percent = (int) Math.round(result.getConfidence() * 100);
            confidenceBar.setProgress(percent);
            resultConfidence.setText(getString(R.string.logos_confidence, percent));
        } else {
            resultStatus.setText(R.string.logos_result_unknown);
            resultTeam.setText(R.string.logos_result_unknown_value);
            List<LogoMatch> matches = result.getMatches();
            int percent = matches.isEmpty()
                    ? 0
                    : (int) Math.round(matches.get(0).getSimilarity() * 100);
            confidenceBar.setProgress(percent);
            resultConfidence.setText(getString(R.string.logos_nearest, percent));
        }

        resultTop.setText(buildTopMatches(result.getMatches()));
        resultModel.setText(getString(R.string.logos_model_line,
                viewModel.getModelName(), result.getInferenceMs()));
    }

    private String buildTopMatches(List<LogoMatch> matches) {
        if (matches == null || matches.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder(getString(R.string.logos_top_title));
        int limit = Math.min(3, matches.size());
        for (int i = 0; i < limit; i++) {
            LogoMatch match = matches.get(i);
            builder.append('\n')
                    .append(i + 1)
                    .append(". ")
                    .append(match.getTeamName())
                    .append(" — ")
                    .append(String.format(Locale.getDefault(), "%.1f%%",
                            match.getSimilarity() * 100));
        }
        return builder.toString();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (pendingPhotoUri != null) {
            outState.putString(STATE_PHOTO_URI, pendingPhotoUri.toString());
        }
    }
}
