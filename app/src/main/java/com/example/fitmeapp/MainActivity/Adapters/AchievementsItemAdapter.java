package com.example.fitmeapp.MainActivity.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Models.AchievementsItem;
import com.example.fitmeapp.R;

import java.util.List;

public class AchievementsItemAdapter extends BaseAdapter<AchievementsItem, AchievementsItemAdapter.AchievementViewHolder> {
    public AchievementsItemAdapter(List<AchievementsItem> items) {
        super(items);
    }

    public class AchievementViewHolder extends RecyclerView.ViewHolder {
        TextView achievementTitle;
        ImageView achievementIcon;

        public AchievementViewHolder(@NonNull View itemView) {
            super(itemView);
            achievementTitle = itemView.findViewById(R.id.stat_title);
            achievementIcon = itemView.findViewById(R.id.stat_icon);
        }
    }

    @NonNull
    @Override
    public AchievementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.achievements_item, parent, false); // Your achievement layout
        return new AchievementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AchievementViewHolder holder, int position) {
        AchievementsItem item = items.get(position);
        holder.achievementTitle.setText(item.getTitle());
        holder.achievementIcon.setImageResource(item.getIcon());
    }
}