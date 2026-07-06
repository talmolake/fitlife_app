package com.example.fitmeapp.MainActivity.Helpers;

import com.example.fitmeapp.MainActivity.Models.Workout;

import java.util.ArrayList;
import java.util.List;

public class WorkoutParserHelper {
    public static List<Workout> workouts = new ArrayList<>();

    public static List<Workout> getWorkouts() {
        return workouts;
    }

    public static void addWorkout(Workout workout) {
        workouts.add(workout);
    }

    public static Workout findWorkoutByTitle(String title) {
        for (Workout w : workouts) {
            if (w.getTitle().equalsIgnoreCase(title)) {
                return w;
            }
        }
        return null;
    }
}
