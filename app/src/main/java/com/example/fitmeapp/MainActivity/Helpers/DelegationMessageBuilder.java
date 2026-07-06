package com.example.fitmeapp.MainActivity.Helpers;

import androidx.annotation.NonNull;

import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;

import java.util.HashSet;
import java.util.Set;

public class DelegationMessageBuilder {

    public static String buildWorkoutDelegationMessage(Workout workout) {

        StringBuilder sb = new StringBuilder();

        sb.append("Workout Delegation:\n\n");
        sb.append("Title: ").append(workout.getTitle()).append("\n");
        sb.append("Category: ").append(workout.getCategory()).append("\n");
        sb.append("Total Time: ").append(workout.getTotalTime()).append(" seconds\n\n");

        sb.append("Exercises:\n");
        Set<String> equipmentSet = appendExercisesAndCollectEquipment(workout, sb);

        sb.append("\nList of Equipment Needed:\n");
        if (equipmentSet.isEmpty()) {
            sb.append("- None\n");
        } else {
            for (String eq : equipmentSet) {
                sb.append("- ").append(eq).append("\n");
            }
        }

        return sb.toString();
    }

    @NonNull
    private static Set<String> appendExercisesAndCollectEquipment(Workout workout, StringBuilder sb) {
        Set<String> equipmentSet = new HashSet<>();

        for (WorkoutExercises ex : workout.getExercises()) {
            String equipment = ex.getEquipment();
            if (equipment == null || equipment.trim().isEmpty()) {
                equipment = "None";
            } else {
                equipmentSet.add(equipment);
            }

            sb.append("- ").append(ex.getName())
                    .append(" (Reps: ").append(ex.getReps())
                    .append(", Time: ").append(ex.getTimePerRep()).append(" secs\n\n")
                    .append(", Calories: ").append(ex.getCalories())
                    .append(", Equipment: ").append(equipment)
                    .append(")\n");
        }

        return equipmentSet;
    }
}
