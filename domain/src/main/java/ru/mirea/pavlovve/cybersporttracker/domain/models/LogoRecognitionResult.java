package ru.mirea.pavlovve.cybersporttracker.domain.models;

import java.util.Collections;
import java.util.List;

/**
 * Результат распознавания логотипа киберспортивной команды.
 */
public class LogoRecognitionResult {

    private final boolean recognized;
    private final String teamName;
    private final double confidence;
    private final String modelName;
    private final long inferenceMs;
    private final List<LogoMatch> matches;
    private final String error;

    private LogoRecognitionResult(boolean recognized,
                                  String teamName,
                                  double confidence,
                                  String modelName,
                                  long inferenceMs,
                                  List<LogoMatch> matches,
                                  String error) {
        this.recognized = recognized;
        this.teamName = teamName;
        this.confidence = confidence;
        this.modelName = modelName;
        this.inferenceMs = inferenceMs;
        this.matches = matches == null ? Collections.emptyList() : matches;
        this.error = error;
    }

    public static LogoRecognitionResult success(String teamName,
                                                double confidence,
                                                String modelName,
                                                long inferenceMs,
                                                List<LogoMatch> matches) {
        return new LogoRecognitionResult(true, teamName, confidence, modelName,
                inferenceMs, matches, null);
    }

    public static LogoRecognitionResult unknown(String modelName,
                                                long inferenceMs,
                                                List<LogoMatch> matches) {
        return new LogoRecognitionResult(false, null, 0d, modelName, inferenceMs,
                matches, null);
    }

    public static LogoRecognitionResult error(String modelName, String error) {
        return new LogoRecognitionResult(false, null, 0d, modelName, 0L,
                Collections.emptyList(), error);
    }

    public boolean isRecognized() {
        return recognized;
    }

    public String getTeamName() {
        return teamName;
    }

    public double getConfidence() {
        return confidence;
    }

    public String getModelName() {
        return modelName;
    }

    public long getInferenceMs() {
        return inferenceMs;
    }

    public List<LogoMatch> getMatches() {
        return matches;
    }

    public String getError() {
        return error;
    }

    public boolean hasError() {
        return error != null && !error.isEmpty();
    }
}
