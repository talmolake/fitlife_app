package com.example.fitmeapp.MainActivity.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Models.WorkOutPlan;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;
import com.example.fitmeapp.R;

import java.util.List;

public class PlanProgressAdapter extends BaseAdapter<WorkOutPlan, PlanProgressAdapter.PlanProgressViewHolder> {

    public PlanProgressAdapter(List<WorkOutPlan> items) {
        super(items);
    }

    public void setPlans(List<WorkOutPlan> updatedPlans) {
        items.clear();
        items.addAll(updatedPlans);
        notifyDataSetChanged();
    }

    public class PlanProgressViewHolder extends RecyclerView.ViewHolder {
        TextView planText;
        TextView exercisesLeft;
        TextView percentage;
        ProgressBar progressBar;

        public PlanProgressViewHolder(@NonNull View itemView) {
            super(itemView);
            planText = itemView.findViewById(R.id.plan_progress_text);
            exercisesLeft = itemView.findViewById(R.id.no_of_exercises_left);
            percentage = itemView.findViewById(R.id.percentage);
            progressBar = itemView.findViewById(R.id.progress_bar);
        }
    }

    @NonNull
    @Override
    public PlanProgressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.plan_progress, parent, false);
        return new PlanProgressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlanProgressViewHolder holder, int position) {
        WorkOutPlan plan = items.get(position);

        // Calculate progress from the workouts in this plan
        ProgressInfo progressInfo = calculatePlanProgress(plan);

        holder.planText.setText(plan.getPlanName());
        holder.exercisesLeft.setText(progressInfo.exercisesLeft + " exercises left");
        holder.percentage.setText(progressInfo.percentage + "%");
        holder.progressBar.setProgress(progressInfo.percentage);
    }

    // Helper method to calculate progress for a plan
    private ProgressInfo calculatePlanProgress(WorkOutPlan plan) {
        int totalExercises = 0;
        int completedExercises = 0;
        int totalProgress = 0;

        // Loop through all workouts in this plan
        for (Workout workout : plan.getWorkouts()) {
            // Loop through all exercises in this workout
            for (WorkoutExercises exercise : workout.getExercises()) {
                totalExercises++;
                totalProgress += exercise.getProgress();

                if (exercise.getProgress() == 100) {
                    completedExercises++;
                }
            }
        }

        int exercisesLeft = totalExercises - completedExercises;
        int percentage = totalExercises > 0 ? totalProgress / totalExercises : 0;

        return new ProgressInfo(exercisesLeft, percentage);
    }

    // Helper class to store progress information
    private static class ProgressInfo {
        int exercisesLeft;
        int percentage;

        ProgressInfo(int exercisesLeft, int percentage) {
            this.exercisesLeft = exercisesLeft;
            this.percentage = percentage;
        }
    }
}