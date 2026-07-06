package com.example.fitmeapp.MainActivity.Models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class WorkoutExercises implements Serializable {

    private String name;
    private String type;
    private int timePerRep;
    private String muscle;
    private String equipment;
    private String difficulty;
    private String instructions;

    private boolean isResumed;
    private int reps;
  //  private int sets;
    private int calories;
    private int progress;

    public WorkoutExercises() {}

    public WorkoutExercises(Exercise ex, int reps, int timePerRep, int calories) {
        this.name = ex.getName();
        this.type = ex.getType();
        this.muscle = ex.getMuscle();
        this.equipment = String.valueOf(ex.getEquipment());
        this.difficulty = ex.getDifficulty();
        this.instructions = ex.getInstructions();
        this.reps = reps;
        this.timePerRep = timePerRep;
        this.calories = calories;
        this.progress = 0;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public int getActiveMinutes() {
        return (int) Math.ceil(timePerRep * reps / 60.0);
    }

    public int getTimePerRep() {
        return timePerRep;
    }

    public void setTimePerRep(int timePerRep) {
        this.timePerRep = timePerRep;
    }

    public String getMuscle() {
        return muscle;
    }

    public String getEquipment() {
        return equipment;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getReps() {
        return reps;
    }


    public int getCalories() {
        return calories;
    }

    public int getProgress() {
        return progress;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }


    public void setCalories(int calories) {
        this.calories = calories;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public boolean isResumed() {
        return isResumed;
    }
    public void pause(){
        isResumed = false;
    }
    public  void  resume(){
        isResumed = true;
    }
}
