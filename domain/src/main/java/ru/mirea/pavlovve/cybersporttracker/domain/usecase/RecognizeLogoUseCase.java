package ru.mirea.pavlovve.cybersporttracker.domain.usecase;

import ru.mirea.pavlovve.cybersporttracker.domain.models.LogoRecognitionResult;
import ru.mirea.pavlovve.cybersporttracker.domain.repository.LogoRecognitionRepository;

public class RecognizeLogoUseCase {
    private final LogoRecognitionRepository logoRecognitionRepository;

    public RecognizeLogoUseCase(LogoRecognitionRepository logoRecognitionRepository) {
        this.logoRecognitionRepository = logoRecognitionRepository;
    }

    public LogoRecognitionResult execute(String imageUri) {
        if (imageUri == null || imageUri.trim().isEmpty()) {
            return LogoRecognitionResult.error(
                    "MobileNetV3-Small / ImageEmbedder", "Не выбрано изображение");
        }
        return logoRecognitionRepository.recognizeLogo(imageUri.trim());
    }
}
