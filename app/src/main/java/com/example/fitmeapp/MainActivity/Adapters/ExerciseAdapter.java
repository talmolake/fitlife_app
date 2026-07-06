package com.example.fitmeapp.MainActivity.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Interfaces.OnAddClick;
import com.example.fitmeapp.MainActivity.Models.Exercise;
import com.example.fitmeapp.R;

import java.util.List;

public class ExerciseAdapter extends BaseAdapter<Exercise, ExerciseAdapter.ExerciseViewHolder> {

    private OnAddClick onExerciseAddClicked;

    public void setOnExerciseAddClicked(OnAddClick onExerciseAddClicked) {
        this.onExerciseAddClicked = onExerciseAddClicked;
    }

    public ExerciseAdapter(List<Exercise> items) {
        super(items);
    }

    public void setExercises(List<Exercise> exercises) {
        this.items = exercises;
        notifyDataSetChanged();
    }

    public static class ExerciseViewHolder extends RecyclerView.ViewHolder {

        public ImageButton addButton;
        TextView name, muscle, equipment, difficulty, calories;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.exerciseName);
            muscle = itemView.findViewById(R.id.exerciseMuscle);
            equipment = itemView.findViewById(R.id.exerciseEquipment);
            difficulty = itemView.findViewById(R.id.exerciseDifficulty);
            calories = itemView.findViewById(R.id.exerciseCalories);
            addButton = itemView.findViewById(R.id.addButton);

        }
    }

    @NonNull
    @Override
    public ExerciseAdapter.ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.exercise_item, parent, false);
        return new ExerciseViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseAdapter.ExerciseViewHolder holder, int position) {

        Exercise ex = items.get(position);

        holder.addButton.setOnClickListener(v -> {
            if (onExerciseAddClicked != null) {
                onExerciseAddClicked.onAdd(items.get(position));
            }
        });

        holder.name.setText(ex.getName() != null ? ex.getName() : "No name");

        holder.muscle.setText(
                "Muscles: " +
                        (ex.getMuscle() != null ? ex.getMuscle().toString() : "None")
        );

        holder.equipment.setText(
                "Equipment: " +
                        (ex.getEquipment() != null ? ex.getEquipment().toString() : "None")
        );

        holder.difficulty.setText(
                "Level: " +
                        (ex.getDifficulty() != null ? ex.getDifficulty() : "N/A")
        );
        holder.calories.setText(
                "Calories: " +
                        (ex.getCalories())
        );
    }
}
