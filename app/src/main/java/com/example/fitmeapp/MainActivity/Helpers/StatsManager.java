package com.example.fitmeapp.MainActivity.Helpers;

import com.example.fitmeapp.MainActivity.Models.QuickStats;
import com.example.fitmeapp.MainActivity.Models.AchievementsItem;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;
import com.example.fitmeapp.R;

import java.util.ArrayList;
import java.util.List;

public class StatsManager {

    private static StatsManager instance;

    private final List<QuickStats> quickStatsList;
    private final List<AchievementsItem> achievementsList;

    private StatsUpdateListener listener;

    private StatsManager() {
        quickStatsList = new ArrayList<>();
        achievementsList = new ArrayList<>();

        // Initialize stats
        quickStatsList.add(new QuickStats("Burnt Calories", 0, R.drawable.calories));
        quickStatsList.add(new QuickStats("Exercises Completed", 0, R.drawable.calories));
        quickStatsList.add(new QuickStats("Workouts Completed", 0, R.drawable.calories));
        quickStatsList.add(new QuickStats("Active Minutes", 0, R.drawable.calories));

        // Initialize achievements
        achievementsList.add(new AchievementsItem("First Workout", R.drawable.award, false));
        achievementsList.add(new AchievementsItem("First Exercise", R.drawable.award, false));
        achievementsList.add(new AchievementsItem("Burn 120 Calories", R.drawable.award, false));
    }

    public static StatsManager getInstance() {
        if (instance == null) instance = new StatsManager();
        return instance;
    }

    public List<QuickStats> getQuickStatsList() {
        // Return a NEW list that always has 0 values
        List<QuickStats> lockedStats = new ArrayList<>();
        lockedStats.add(new QuickStats("Burnt Calories", 0, R.drawable.calories));
        lockedStats.add(new QuickStats("Exercises Completed", 0, R.drawable.calories));
        lockedStats.add(new QuickStats("Workouts Completed", 0, R.drawable.calories));
        lockedStats.add(new QuickStats("Active Minutes", 0, R.drawable.calories));
        return lockedStats;
    }

    public List<AchievementsItem> getAchievementsList() {
        return achievementsList;
    }

    public void setListener(StatsUpdateListener listener) {
        this.listener = listener;
    }

    // --- Triggered whenever a new workout is added ---
    public void workoutCreated() {
        quickStatsList.get(2).setStat(quickStatsList.get(2).getStat() + 1); // Workouts Completed
        if (!achievementsList.get(0).isUnlocked()) {
            achievementsList.get(0).setUnlocked(true); // First Workout
        }
        notifyUpdate();
    }

    public void exerciseCompleted(int calories, int activeMinutes) {
        quickStatsList.get(0).setStat(quickStatsList.get(0).getStat() + calories); // Burnt Calories
        quickStatsList.get(1).setStat(quickStatsList.get(1).getStat() + 1); // Exercises Completed
        quickStatsList.get(3).setStat(quickStatsList.get(3).getStat() + activeMinutes); // Active Minutes

        if (!achievementsList.get(1).isUnlocked()) {
            achievementsList.get(1).setUnlocked(true); // First Exercise
        }

        if (quickStatsList.get(0).getStat() >= 120 && !achievementsList.get(2).isUnlocked()) {
            achievementsList.get(2).setUnlocked(true); // Burn 120 Calories
        }

        notifyUpdate();
    }

    // --- Recalculate all stats from existing workouts (for first load) ---
    public void recalculateAllStats(List<Workout> workouts) {
        // Reset stats
        quickStatsList.get(0).setStat(0); // Burnt Calories
        quickStatsList.get(1).setStat(0); // Exercises Completed
        quickStatsList.get(2).setStat(0); // Workouts Completed
        quickStatsList.get(3).setStat(0); // Active Minutes

        // Reset achievements
        for (AchievementsItem ai : achievementsList) {
            ai.setUnlocked(false);
        }

        // Recalculate correctly without triggering listeners
        for (Workout w : workouts) {
            quickStatsList.get(2).setStat(quickStatsList.get(2).getStat() + 1); // Workouts Completed

            for (WorkoutExercises ex : w.getExercises()) {
                quickStatsList.get(0).setStat(quickStatsList.get(0).getStat() + ex.getCalories());
                quickStatsList.get(1).setStat(quickStatsList.get(1).getStat() + 1);
                quickStatsList.get(3).setStat(quickStatsList.get(3).getStat() + ex.getActiveMinutes());
            }
        }

        // Re-unlock achievements
        if (quickStatsList.get(2).getStat() > 0) achievementsList.get(0).setUnlocked(true);
        if (quickStatsList.get(1).getStat() > 0) achievementsList.get(1).setUnlocked(true);
        if (quickStatsList.get(0).getStat() >= 120) achievementsList.get(2).setUnlocked(true);

        notifyUpdate();
    }

    private void notifyUpdate() {
        if (listener != null) listener.onStatsUpdated(quickStatsList, achievementsList);
    }

    public int countUnlockedAchievements(List<AchievementsItem> achievements) {
        int count = 0;
        for (AchievementsItem item : achievements) {
            if (item.isUnlocked()) count++;
        }
        return count;
    }

    public interface StatsUpdateListener {
        void onStatsUpdated(List<QuickStats> quickStats, List<AchievementsItem> achievements);
    }
}
