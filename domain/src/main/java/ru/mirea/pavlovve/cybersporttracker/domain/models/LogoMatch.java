package ru.mirea.pavlovve.cybersporttracker.domain.models;

/**
 * Один кандидат распознавания логотипа: название команды и косинусное сходство.
 */
public class LogoMatch {

    private final String teamName;
    private final double similarity;

    public LogoMatch(String teamName, double similarity) {
        this.teamName = teamName;
        this.similarity = similarity;
    }

    public String getTeamName() {
        return teamName;
    }

    public double getSimilarity() {
        return similarity;
    }
}
