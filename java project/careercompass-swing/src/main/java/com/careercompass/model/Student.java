package com.careercompass.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class Student implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String email;
    private String password;
    private String degree;
    private int semester;
    private ArrayList<Skill> skills;
    private ArrayList<String> interests;
    private Career recommendedCareer;
    private double careerMatchPercentage;
    private AssessmentResult assessmentResult;
    private Progress progress;

    public Student() {
        skills = new ArrayList<>();
        interests = new ArrayList<>();
    }

    public Student(String id, String name, String email, String password, String degree,
                   int semester, ArrayList<Skill> skills, ArrayList<String> interests,
                   Career recommendedCareer, double careerMatchPercentage) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.degree = degree;
        this.semester = semester;
        setSkills(skills);
        setInterests(interests);
        this.recommendedCareer = recommendedCareer;
        this.careerMatchPercentage = careerMatchPercentage;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public ArrayList<Skill> getSkills() {
        return skills;
    }

    public void setSkills(ArrayList<Skill> skills) {
        this.skills = skills == null ? new ArrayList<>() : new ArrayList<>(skills);
    }

    public ArrayList<String> getInterests() {
        return interests;
    }

    public void setInterests(ArrayList<String> interests) {
        this.interests = interests == null ? new ArrayList<>() : new ArrayList<>(interests);
    }

    public Career getRecommendedCareer() {
        return recommendedCareer;
    }

    public void setRecommendedCareer(Career recommendedCareer) {
        this.recommendedCareer = recommendedCareer;
    }

    public double getCareerMatchPercentage() {
        return careerMatchPercentage;
    }

    public void setCareerMatchPercentage(double careerMatchPercentage) {
        this.careerMatchPercentage = careerMatchPercentage;
    }

    public AssessmentResult getAssessmentResult() {
        return assessmentResult;
    }

    public void setAssessmentResult(AssessmentResult assessmentResult) {
        this.assessmentResult = assessmentResult;
    }

    public Progress getProgress() {
        return progress;
    }

    public void setProgress(Progress progress) {
        this.progress = progress;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", degree='" + degree + '\'' +
                ", semester=" + semester +
                ", skills=" + skills +
                ", interests=" + interests +
                ", recommendedCareer=" + recommendedCareer +
                ", careerMatchPercentage=" + careerMatchPercentage +
                '}';
    }
}