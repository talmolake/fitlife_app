package com.example.fitmeapp.MainActivity.Interfaces;

import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;

public interface WorkoutExerciseListener {
    void onEquipmentClicked(WorkoutExercises workoutExercises);
    void onInstructionsClicked(WorkoutExercises workoutExercises);

    void onProgressChanged(WorkoutExercises exercises, int progress);

    void onExerciseStarted(WorkoutExercises exercises, int position);
}
