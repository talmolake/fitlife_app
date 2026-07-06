package com.example.fitmeapp.MainActivity.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Models.QuickStats;
import com.example.fitmeapp.R;

import java.util.List;

public class QuickStatsAdapter extends BaseAdapter<QuickStats, QuickStatsAdapter.QuickStatViewHolder>{
    public QuickStatsAdapter(List<QuickStats> items) {
        super(items);
    }
    public class QuickStatViewHolder extends RecyclerView.ViewHolder {

        TextView goal;
        TextView stat;
        ImageView icon;
        public QuickStatViewHolder(@NonNull View itemView) {
            super(itemView);

            goal = itemView.findViewById(R.id.stat_title);
            stat = itemView.findViewById(R.id.stat_value);
            icon = itemView.findViewById(R.id.stat_icon);
        }
    }

    @NonNull
    @Override
    public QuickStatsAdapter.QuickStatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.quick_stats_item, parent, false);
        return new QuickStatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuickStatsAdapter.QuickStatViewHolder holder, int position) {
        QuickStats item = items.get(position);
        holder.goal.setText(item.getGoal());
        holder.stat.setText(item.getStat() + " kcal");
        holder.icon.setImageResource(item.getIcon());

        if (item.getStat() == 0) {
            // Grey out
            holder.itemView.setAlpha(0.4f);
        } else {
            // Fully visible
            holder.itemView.setAlpha(1.0f);
        }
    }


}
