package com.example.fitmeapp.MainActivity.Models;

public class PlanProgress {
    private String planName;
    private int exercisesLeft;
    private int percentage;

    public PlanProgress(String planName, int exercisesLeft, int percentage) {
        this.planName = planName;
        this.exercisesLeft = exercisesLeft;
        this.percentage = percentage;
    }

    // Getters
    public String getPlanName() { return planName; }
    public int getExercisesLeft() { return exercisesLeft; }
    public int getPercentage() { return percentage; }
}