package com.example.fitmeapp.MainActivity.Interfaces;

import com.example.fitmeapp.MainActivity.Models.Workout;

public interface WorkoutOptionListener {
    void onEditSelected(Workout workout, int position);
    void onDeleteSelected(Workout workout, int position);
    void onDelegateSelected(Workout workout, int position);
}
