package com.example.fitmeapp.MainActivity.Models;

import java.io.Serializable;

public class WorkoutSummary implements Serializable {
    private String title;
    private String category;
    private int totalTime;
    private int exercisesCount;
    private int equipmentCount;
    private int imageResource;
    public WorkoutSummary(String title, String category, int totalTime, int exercisesCount, int equipmentCount, int imageResource) {
        this.title = title;
        this.category = category;
        this.totalTime = totalTime;
        this.exercisesCount = exercisesCount;
        this.equipmentCount = equipmentCount;
        this.imageResource = imageResource;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public int getExercisesCount() {
        return exercisesCount;
    }

    public int getEquipmentCount() {
        return equipmentCount;
    }

    public int getImageResource() {
        return imageResource;
    }
    public void setTotalTime(int totalTime) {
        this.totalTime = totalTime;
    }

    public void setExercisesCount(int exercisesCount) {
        this.exercisesCount = exercisesCount;
    }

    public void setEquipmentCount(int equipmentCount) {
        this.equipmentCount = equipmentCount;
    }
}
