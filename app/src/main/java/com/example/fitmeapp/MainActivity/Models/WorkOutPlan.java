package com.example.fitmeapp.MainActivity.Models;

import java.util.List;

public class WorkOutPlan {

    private final int Id;
    private String planName;
    private List<Workout> workouts;

    public WorkOutPlan(int id, String planName, List<Workout> workouts) {
        Id = id;
        this.planName = planName;
        this.workouts = workouts;
    }


    public int getId() {
        return Id;
    }

    public String getPlanName() {
        return planName;
    }

    public List<Workout> getWorkouts() {
        return workouts;
    }


    public PlanProgress getProgress() {

        int totalExercises = 0;
        int completedExercises = 0;

        if (workouts == null || workouts.isEmpty()) {
            return new PlanProgress(planName, 0, 0);
        }

        for (Workout workout : workouts) {
            if (workout.getExercises() == null) continue;

            for (WorkoutExercises ex : workout.getExercises()) {
                totalExercises++;

                // Completed if progress = 100%
                if (ex.getProgress() >= 100) {
                    completedExercises++;
                }
            }
        }

        int exercisesLeft = totalExercises - completedExercises;

        int percentage = 0;
        if (totalExercises > 0) {
            percentage = (int) (((float) completedExercises / totalExercises) * 100f);
        }

        return new PlanProgress(planName, exercisesLeft, percentage);
    }
}
