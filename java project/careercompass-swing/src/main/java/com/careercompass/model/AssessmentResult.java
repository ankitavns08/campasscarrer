package com.careercompass.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;

public class AssessmentResult implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private Student student;
    private Career recommendedCareer;
    private HashMap<String, String> answers;
    private HashMap<String, Integer> careerScores;
    private double score;
    private double careerMatchPercentage;

    public AssessmentResult() {
        answers = new HashMap<>();
        careerScores = new HashMap<>();
    }

    public AssessmentResult(String id, Student student, Career recommendedCareer,
                            HashMap<String, String> answers, double score,
                            double careerMatchPercentage) {
        this.id = id;
        this.student = student;
        this.recommendedCareer = recommendedCareer;
        setAnswers(answers);
        careerScores = new HashMap<>();
        this.score = score;
        this.careerMatchPercentage = careerMatchPercentage;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Career getRecommendedCareer() {
        return recommendedCareer;
    }

    public void setRecommendedCareer(Career recommendedCareer) {
        this.recommendedCareer = recommendedCareer;
    }

    public HashMap<String, String> getAnswers() {
        return answers;
    }

    public void setAnswers(HashMap<String, String> answers) {
        this.answers = answers == null ? new HashMap<>() : new HashMap<>(answers);
    }

    public HashMap<String, Integer> getCareerScores() {
        return careerScores;
    }

    public void setCareerScores(HashMap<String, Integer> careerScores) {
        this.careerScores = careerScores == null ? new HashMap<>() : new HashMap<>(careerScores);
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public double getCareerMatchPercentage() {
        return careerMatchPercentage;
    }

    public void setCareerMatchPercentage(double careerMatchPercentage) {
        this.careerMatchPercentage = careerMatchPercentage;
    }

    @Override
    public String toString() {
        return "AssessmentResult{" +
                "id='" + id + '\'' +
                ", student=" + student +
                ", recommendedCareer=" + recommendedCareer +
                ", answers=" + answers +
                ", careerScores=" + careerScores +
                ", score=" + score +
                ", careerMatchPercentage=" + careerMatchPercentage +
                '}';
    }
}