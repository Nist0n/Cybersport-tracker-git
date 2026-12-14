package ru.mirea.pavlovve.cybersporttracker.domain.repository;

import ru.mirea.pavlovve.cybersporttracker.domain.models.LogoRecognitionResult;

public interface LogoRecognitionRepository {

    LogoRecognitionResult recognizeLogo(String imageUri);
}
