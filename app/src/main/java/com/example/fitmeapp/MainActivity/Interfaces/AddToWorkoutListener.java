package com.example.fitmeapp.MainActivity.Interfaces;

import com.example.fitmeapp.MainActivity.Models.Exercise;
import com.example.fitmeapp.MainActivity.Models.Workout;

public interface AddToWorkoutListener {
    void onWorkoutCreated(Workout workout);
    void onWorkoutUpdated(Workout workout, int position);
}
