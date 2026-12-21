package com.careercompass.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class Career implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private String title;
    private String description;
    private ArrayList<Skill> requiredSkills;
    private ArrayList<String> relatedInterests;

    public Career() {
        requiredSkills = new ArrayList<>();
        relatedInterests = new ArrayList<>();
    }

    public Career(String id, String title, String description, ArrayList<Skill> requiredSkills,
                  ArrayList<String> relatedInterests) {
        this.id = id;
        this.title = title;
        this.description = description;
        setRequiredSkills(requiredSkills);
        setRelatedInterests(relatedInterests);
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

    public ArrayList<Skill> getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(ArrayList<Skill> requiredSkills) {
        this.requiredSkills = requiredSkills == null ? new ArrayList<>() : new ArrayList<>(requiredSkills);
    }

    public ArrayList<String> getRelatedInterests() {
        return relatedInterests;
    }

    public void setRelatedInterests(ArrayList<String> relatedInterests) {
        this.relatedInterests = relatedInterests == null
                ? new ArrayList<>()
                : new ArrayList<>(relatedInterests);
    }

    @Override
    public String toString() {
        return "Career{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", requiredSkills=" + requiredSkills +
                ", relatedInterests=" + relatedInterests +
                '}';
    }
}