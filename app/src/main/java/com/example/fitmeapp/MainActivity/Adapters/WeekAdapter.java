package com.example.fitmeapp.MainActivity.Adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.R;

import java.util.Calendar;
import java.util.List;

public class WeekAdapter extends RecyclerView.Adapter<WeekAdapter.DayViewHolder> {

    private List<Calendar> weekDays;
    private Calendar today;
    private OnDayClickListener listener;

    public interface OnDayClickListener {
        void onDayClick(Calendar date);
    }

    public WeekAdapter(List<Calendar> weekDays, OnDayClickListener listener) {
        this.weekDays = weekDays;
        this.today = Calendar.getInstance();
        this.listener = listener;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.day_cell, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        Calendar day = weekDays.get(position);

        String[] days = {"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};
        holder.dayOfWeek.setText(days[day.get(Calendar.DAY_OF_WEEK)-1]);

        // Set day number
        holder.dayOfMonth.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        // Highlight today
        if (day.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                day.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) {
            holder.dayOfMonth.setTextColor(Color.WHITE);
            holder.dayCellRoot.setBackgroundResource(R.drawable.selected_day_bg);
        } else {
            holder.dayOfMonth.setTextColor(Color.BLACK);
            holder.dayCellRoot.setBackground(null);
        }

        boolean hasWorkout = false; // check if workout is scheduled for this date
        holder.workoutDot.setVisibility(hasWorkout ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDayClick(day);
        });
    }

    @Override
    public int getItemCount() {
        return weekDays.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        TextView dayOfWeek, dayOfMonth;
        View workoutDot;
        LinearLayout dayCellRoot;

        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            dayCellRoot = itemView.findViewById(R.id.day_cell_root);
            dayOfWeek = itemView.findViewById(R.id.day_of_week);
            dayOfMonth = itemView.findViewById(R.id.day_of_month);
            workoutDot = itemView.findViewById(R.id.workout_dot);
        }
    }
}
