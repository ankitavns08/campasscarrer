package com.careercompass.model;

import java.io.Serial;
import java.io.Serializable;

public class Skill implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String description;
    private String category;
    private int proficiencyLevel;

    public Skill() {
    }

    public Skill(String id, String name, String description, String category, int proficiencyLevel) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.proficiencyLevel = proficiencyLevel;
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

    public int getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(int proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    @Override
    public String toString() {
        return "Skill{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", proficiencyLevel=" + proficiencyLevel +
                '}';
    }
}