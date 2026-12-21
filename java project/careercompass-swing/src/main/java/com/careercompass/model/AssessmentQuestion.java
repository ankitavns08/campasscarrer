package com.careercompass.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class AssessmentQuestion implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private String questionText;
    private String category;
    private ArrayList<String> options;

    public AssessmentQuestion() {
        options = new ArrayList<>();
    }

    public AssessmentQuestion(String id, String questionText, String category, ArrayList<String> options) {
        this.id = id;
        this.questionText = questionText;
        this.category = category;
        setOptions(options);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public ArrayList<String> getOptions() {
        return options;
    }

    public void setOptions(ArrayList<String> options) {
        this.options = options == null ? new ArrayList<>() : new ArrayList<>(options);
    }

    @Override
    public String toString() {
        return "AssessmentQuestion{" +
                "id='" + id + '\'' +
                ", questionText='" + questionText + '\'' +
                ", category='" + category + '\'' +
                ", options=" + options +
                '}';
    }
}