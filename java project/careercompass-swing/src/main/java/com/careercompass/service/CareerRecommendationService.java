package com.careercompass.service;

import com.careercompass.data.AppData;
import com.careercompass.model.AssessmentQuestion;
import com.careercompass.model.Career;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CareerRecommendationService {
    private static final Map<String, List<String>> CAREER_KEYWORDS = Map.of(
            "software-developer", List.of(
                    "software", "application", "programming", "program", "bug", "desktop tool",
                    "working example", "requirements", "reliable", "architecture", "implement",
                    "feature", "performance", "product development", "programs and tools"
            ),
            "data-analyst", List.of(
                    "data", "dataset", "statistics", "statistic", "trend", "visualiz", "finding",
                    "evidence", "insight", "metric", "chart", "report", "research", "business"
            ),
            "ai-ml-engineer", List.of(
                    "intelligent", "pattern", "machine learning", "prediction", "predictive", "model",
                    "mathematics", "algorithm", "experiment", "training", "recognize patterns"
            ),
            "web-developer", List.of(
                    "website", "web", "browser", "interface", "responsive", "front-end", "web page",
                    "digital experience", "application", "feature", "create a small working example"
            ),
            "cybersecurity-analyst", List.of(
                    "protect", "network", "security", "risk", "alert", "intrusion", "incident",
                    "safer", "monitor", "investigat", "threat", "security operations"
            )
    );

    public LinkedHashMap<String, Integer> calculateCareerScores(
            List<AssessmentQuestion> questions, Map<String, String> answers) {
        LinkedHashMap<String, Integer> scores = new LinkedHashMap<>();
        for (String careerId : AppData.getCareers().keySet()) {
            scores.put(careerId, 0);
        }

        for (AssessmentQuestion question : questions) {
            String selectedAnswer = answers.get(question.getId());
            if (selectedAnswer == null) {
                continue;
            }
            String answerText = selectedAnswer.toLowerCase(Locale.ROOT);
            for (String careerId : scores.keySet()) {
                List<String> keywords = CAREER_KEYWORDS.getOrDefault(careerId, List.of());
                if (containsKeyword(answerText, keywords)) {
                    scores.merge(careerId, 1, Integer::sum);
                }
            }
        }
        return scores;
    }

    public Career recommendCareer(Map<String, Integer> careerScores) {
        String recommendedCareerId = null;
        int highestScore = Integer.MIN_VALUE;
        for (String careerId : AppData.getCareers().keySet()) {
            int score = careerScores.getOrDefault(careerId, 0);
            if (score > highestScore) {
                highestScore = score;
                recommendedCareerId = careerId;
            }
        }
        return recommendedCareerId == null ? null : AppData.getCareer(recommendedCareerId);
    }

    public int calculateTotalScore(Map<String, Integer> careerScores) {
        return careerScores.values().stream().mapToInt(Integer::intValue).sum();
    }

    public double calculateMatchPercentage(Map<String, Integer> careerScores, int questionCount) {
        if (careerScores.isEmpty() || questionCount <= 0) {
            return 0.0;
        }
        int highestScore = careerScores.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        return highestScore * 100.0 / questionCount;
    }

    private boolean containsKeyword(String answer, List<String> keywords) {
        for (String keyword : keywords) {
            if (answer.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
