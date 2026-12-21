package com.careercompass.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class Progress implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String id;
    private String careerId;
    private Student student;
    private ArrayList<RoadmapItem> roadmapItems;
    private double completionPercentage;

    public Progress() {
        roadmapItems = new ArrayList<>();
    }

    public Progress(String id, Student student, ArrayList<RoadmapItem> roadmapItems,
                    double completionPercentage) {
        this.id = id;
        this.student = student;
        setRoadmapItems(roadmapItems);
        this.completionPercentage = completionPercentage;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCareerId() {
        return careerId;
    }

    public void setCareerId(String careerId) {
        this.careerId = careerId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public ArrayList<RoadmapItem> getRoadmapItems() {
        return roadmapItems;
    }

    public void setRoadmapItems(ArrayList<RoadmapItem> roadmapItems) {
        this.roadmapItems = roadmapItems == null ? new ArrayList<>() : new ArrayList<>(roadmapItems);
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    @Override
    public String toString() {
        return "Progress{" +
                "id='" + id + '\'' +
            ", careerId='" + careerId + '\'' +
                ", student=" + student +
                ", roadmapItems=" + roadmapItems +
                ", completionPercentage=" + completionPercentage +
                '}';
    }
}