package ru.mirea.pavlovve.cybersporttracker.presentation.logos;

import ru.mirea.pavlovve.cybersporttracker.domain.models.LogoRecognitionResult;

public class LogosUiState {

    private final boolean processing;
    private final String imageUri;
    private final LogoRecognitionResult result;

    public LogosUiState(boolean processing, String imageUri, LogoRecognitionResult result) {
        this.processing = processing;
        this.imageUri = imageUri;
        this.result = result;
    }

    public boolean isProcessing() {
        return processing;
    }

    public String getImageUri() {
        return imageUri;
    }

    public LogoRecognitionResult getResult() {
        return result;
    }
}
