package com.example.fitmeapp.MainActivity.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Helpers.ModalHelper;
import com.example.fitmeapp.MainActivity.Interfaces.WorkoutExerciseListener;
import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;
import com.example.fitmeapp.R;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class WorkoutExercisesAdapter extends BaseAdapter<WorkoutExercises, WorkoutExercisesAdapter.WorkoutExerciseViewHolder> {

    private WorkoutExerciseListener listener;

    public WorkoutExercisesAdapter(List<WorkoutExercises> items, WorkoutExerciseListener listener) {
        super(items);
        this.listener = listener;
    }

    public class WorkoutExerciseViewHolder extends RecyclerView.ViewHolder {
        TextView name, repsSets, calories, equipment, instructions;
        SeekBar progress;
        ImageButton resumeBtn;

        public WorkoutExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.exercise_name);
            repsSets = itemView.findViewById(R.id.exercise_reps_sets);
            calories = itemView.findViewById(R.id.exercise_calories);
            equipment = itemView.findViewById(R.id.exercise_equipment);
            instructions = itemView.findViewById(R.id.exercise_instructions);
            progress = itemView.findViewById(R.id.exercise_progress);
            resumeBtn = itemView.findViewById(R.id.resume_btn);
        }
    }

    @NonNull
    @Override
    public WorkoutExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.workout_exercise_item, parent, false);
        return new WorkoutExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutExerciseViewHolder holder, int position) {
        int currentPosition = holder.getAdapterPosition();
        if (currentPosition == RecyclerView.NO_POSITION) return;

        WorkoutExercises exercises = items.get(currentPosition);

        holder.name.setText(exercises.getName());
        holder.repsSets.setText("Reps: " + exercises.getReps() + " | Time/R: " + exercises.getTimePerRep() + "s");
        holder.calories.setText("Calories: " + exercises.getCalories());

        holder.equipment.setOnClickListener(v -> {
            ModalHelper.showEquipmentModal(v.getContext(), exercises);
        });

        holder.instructions.setOnClickListener(v -> {
            ModalHelper.showInstructionsModal(v.getContext(), exercises);
        });

        // Set progress
        holder.progress.setProgress(exercises.getProgress());

        // SeekBar listener
        holder.progress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            int tempProgress = 0;

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) tempProgress = progress;
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int adapterPos = holder.getAdapterPosition();
                if (adapterPos != RecyclerView.NO_POSITION) {
                    WorkoutExercises exercise = items.get(adapterPos);
                    ModalHelper.showProgressDialog(
                            holder.itemView.getContext(),
                            exercise,
                            seekBar,
                            tempProgress,
                            () -> {
                                // Update model and notify listener
                                exercise.setProgress(tempProgress);
                                holder.progress.setProgress(tempProgress);
                                if (listener != null)
                                    listener.onProgressChanged(exercise, tempProgress);
                            });
                }
            }
        });

        // Resume / Start button
        holder.resumeBtn.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION && listener != null) {
                WorkoutExercises exercise = items.get(adapterPos);
                listener.onExerciseStarted(exercise, adapterPos);
            }
        });
    }
}
