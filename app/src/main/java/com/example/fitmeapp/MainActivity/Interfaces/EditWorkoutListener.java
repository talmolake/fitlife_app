package com.example.fitmeapp.MainActivity.Interfaces;

import com.example.fitmeapp.MainActivity.Models.Workout;

public interface EditWorkoutListener {
    void onWorkoutItemEdited(Workout workout, int position);
}
