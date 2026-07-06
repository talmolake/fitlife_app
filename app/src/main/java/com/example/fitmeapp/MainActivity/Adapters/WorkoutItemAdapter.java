package com.example.fitmeapp.MainActivity.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Interfaces.OnWorkoutClickListener;
import com.example.fitmeapp.MainActivity.Interfaces.OnWorkoutLongPressListener;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.MainActivity.Models.WorkoutSummary;
import com.example.fitmeapp.R;

import java.util.List;

public class WorkoutItemAdapter extends BaseAdapter<Workout, WorkoutItemAdapter.WorkoutViewHolder>{

    private OnWorkoutClickListener listener;
    public  WorkoutItemAdapter(List<Workout> items){
        super(items);

    }
    public void setWorkouts(List<Workout> workouts) {
        this.items = workouts;
    }

    private OnWorkoutLongPressListener onWorkoutLongClickListener;

    public void setOnWorkoutLongClickListener(OnWorkoutLongPressListener onWorkoutLongClickListener) {
        this.onWorkoutLongClickListener = onWorkoutLongClickListener;
    }

    public Workout getWorkoutAt(int position) {
        return items.get(position);
    }

    private int getImageForCategory(String category) {
        if (category == null) return R.drawable.cardio;

        switch (category.toLowerCase()) {
            case "cardio":
                return R.drawable.cardio;
            case "yoga":
                return R.drawable.yoga;
            case "pilates":
                return R.drawable.pilates;
            case "hiit":
                return R.drawable.hiitt;
            default:
                return R.drawable.cardio;
        }
    }
    public static class WorkoutViewHolder extends RecyclerView.ViewHolder{

        ImageView img;
        TextView title, category, noOfExercises, noOfEquipment, time;

        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);

            img = itemView.findViewById(R.id.icon);
            title = itemView.findViewById(R.id.title);
            category = itemView.findViewById(R.id.category);
            noOfExercises = itemView.findViewById(R.id.no_of_exercises);
            noOfEquipment = itemView.findViewById(R.id.no_of_equipment_needed);
            time = itemView.findViewById(R.id.time);

        }
    }
    @NonNull
    @Override
    public WorkoutItemAdapter.WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.workout_card_frame, parent, false);
        return new WorkoutViewHolder(view);
    }

    public void setOnWorkoutClickListener(OnWorkoutClickListener listener) {
        this.listener = listener;
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutItemAdapter.WorkoutViewHolder holder, int position) {
        Workout item = items.get(position);
        holder.title.setText(item.getTitle());
        holder.category.setText("Category: " + item.getCategory());
        holder.noOfExercises.setText(item.getExercises().size() + " exercises");
        holder.noOfEquipment.setText(item.getEquipmentCount() + " equipment");
        holder.time.setText(item.getTotalTime() + "s");
        int imageRes = getImageForCategory(item.getCategory());
        holder.img.setImageResource(imageRes);

        //Click Listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                WorkoutSummary summary = new WorkoutSummary(
                        item.getTitle(),
                        item.getCategory(),
                        item.getTotalTime(),
                        item.getExercises().size(),
                        item.getEquipmentCount(),
                        imageRes
                );
                listener.onWorkoutClick(summary);
            }
        });


        //long press bruh
        holder.itemView.setOnLongClickListener(v -> {
            if (onWorkoutLongClickListener != null) {
                onWorkoutLongClickListener.onWorkoutLongPress(item, position);
                return true;
            }
            return false;
        });
    }
}

