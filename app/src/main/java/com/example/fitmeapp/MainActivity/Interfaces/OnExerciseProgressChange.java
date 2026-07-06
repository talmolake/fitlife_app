package com.example.fitmeapp.MainActivity.Interfaces;

import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;

public interface OnExerciseProgressChange {
    void onProgressChanged(WorkoutExercises exercise, int progress);
}
