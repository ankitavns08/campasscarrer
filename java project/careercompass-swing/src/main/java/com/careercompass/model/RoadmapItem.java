package com.careercompass.model;

import java.io.Serial;
import java.io.Serializable;

public class RoadmapItem implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private String title;
    private String description;
    private String category;
    private int durationWeeks;
    private boolean completed;

    public RoadmapItem() {
    }

    public RoadmapItem(String id, String title, String description, String category,
                       int durationWeeks, boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.durationWeeks = durationWeeks;
        this.completed = completed;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getDurationWeeks() {
        return durationWeeks;
    }

    public void setDurationWeeks(int durationWeeks) {
        this.durationWeeks = durationWeeks;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    @Override
    public String toString() {
        return "RoadmapItem{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", category='" + category + '\'' +
                ", durationWeeks=" + durationWeeks +
                ", completed=" + completed +
                '}';
    }
}