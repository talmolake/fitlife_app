package com.example.fitmeapp.MainActivity.Models;

public class Exercise {

    private int id;
    private String name;
    private String type;
    private String muscle;
    private String equipment;
    private String difficulty;

    private String instructions;

    private int calories;
    private int reps;
    private int sets;

    public Exercise() {}

    public Exercise(int id, String name, String type, String muscle, String equipment, String difficulty, String instructions, int calories, int reps, int sets) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.muscle = muscle;
        this.equipment = equipment;
        this.difficulty = difficulty;
        this.instructions = instructions;
        this.calories = calories;
        this.reps = reps;
        this.sets = sets;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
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


    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public int getReps() {
        return reps;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public int getSets() {
        return sets;
    }

    public void setSets(int sets) {
        this.sets = sets;
    }
}

