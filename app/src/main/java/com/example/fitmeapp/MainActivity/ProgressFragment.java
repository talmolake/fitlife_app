package com.example.fitmeapp.MainActivity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Adapters.AchievementsItemAdapter;
import com.example.fitmeapp.MainActivity.Adapters.PlanProgressAdapter;
import com.example.fitmeapp.MainActivity.Adapters.QuickStatsAdapter;
import com.example.fitmeapp.MainActivity.Helpers.EmptyStateHelper;
import com.example.fitmeapp.MainActivity.Helpers.RecyclerViewHelper;
import com.example.fitmeapp.MainActivity.Helpers.StatsManager;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutManagerHelper;
import com.example.fitmeapp.MainActivity.Interfaces.ToolbarModeProvider;
import com.example.fitmeapp.MainActivity.Models.AchievementsItem;
import com.example.fitmeapp.MainActivity.Models.WorkOutPlan;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProgressFragment extends Fragment implements ToolbarModeProvider {

    private PlanProgressAdapter planProgressAdapter;
    private QuickStatsAdapter quickStatsAdapter;
    private AchievementsItemAdapter achievementsAdapter;
    private TextView totalAB;
    private TextView emptyAchievements;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View rootView = inflater.inflate(R.layout.fragment_progress, container, false);
        StatsManager statsManager = StatsManager.getInstance();

        // --- QUICK STATS ---
        RecyclerView quickStatistics = rootView.findViewById(R.id.quick_stats_cat);
        quickStatistics.setLayoutManager(new GridLayoutManager(getContext(), 2));
        quickStatsAdapter = new QuickStatsAdapter(statsManager.getQuickStatsList());
        RecyclerViewHelper.setupRecyclerView(quickStatistics, quickStatsAdapter, getContext(), true, 2, false, null);

        // --- ACHIEVEMENTS ---
        RecyclerView achievementsRecycler = rootView.findViewById(R.id.badges);
        emptyAchievements = rootView.findViewById(R.id.achievements_empty_message);
        achievementsRecycler.setLayoutManager(new GridLayoutManager(getContext(), 3));
        achievementsAdapter = new AchievementsItemAdapter(statsManager.getAchievementsList());
        RecyclerViewHelper.setupRecyclerView(achievementsRecycler, achievementsAdapter, getContext(), true, 3, false, null);
        updateAchievementsVisibility(statsManager.getAchievementsList(), achievementsRecycler, emptyAchievements);

        totalAB = rootView.findViewById(R.id.total_a_b);
        totalAB.setText("Total: " + statsManager.countUnlockedAchievements(statsManager.getAchievementsList()));

        // --- PLAN PROGRESS ---
        RecyclerView planProgress = rootView.findViewById(R.id.plan_list);
        TextView emptyMessage = rootView.findViewById(R.id.emptyMessage);
        planProgress.setLayoutManager(new GridLayoutManager(getContext(), 1));
        planProgressAdapter = new PlanProgressAdapter(convertWorkoutsToPlans());
        RecyclerViewHelper.setupRecyclerView(planProgress, planProgressAdapter, getContext(), true, 1, false, null);
        EmptyStateHelper.setupEmptyState(planProgress, emptyMessage, planProgressAdapter);

        // --- LISTENER FOR WORKOUT CHANGES ---
        WorkoutManagerHelper.getInstance().addWorkoutChangeListener(workoutListener);

        // --- LISTENER FOR STATS UPDATES ---
        statsManager.setListener((quickStats, achievements) -> {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (quickStatsAdapter != null) quickStatsAdapter.notifyDataSetChanged();
                    if (achievementsAdapter != null) achievementsAdapter.notifyDataSetChanged();

                    totalAB.setText("Total: " + statsManager.countUnlockedAchievements(achievements));
                });
            }
        });

        return rootView;
    }

    private final Runnable workoutListener = () -> {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                List<Workout> workouts = WorkoutManagerHelper.getInstance().getUserWorkouts();
                StatsManager.getInstance().recalculateAllStats(workouts);

                // Update plan progress
                if (planProgressAdapter != null) {
                    planProgressAdapter.setPlans(convertWorkoutsToPlans());
                }
            });
        }
    };

    private void updateAchievementsVisibility(
            List<AchievementsItem> achievements,
            RecyclerView recycler,
            TextView emptyMessage
    ) {
        boolean show = false;

        for (AchievementsItem a : achievements) {
            if (a.isUnlocked()) {
                show = true;
                break;
            }
        }

        if (show) {
            recycler.setVisibility(View.VISIBLE);
            emptyMessage.setVisibility(View.GONE);
        } else {
            recycler.setVisibility(View.GONE);
            emptyMessage.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (planProgressAdapter != null) {
            planProgressAdapter.setPlans(convertWorkoutsToPlans());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        WorkoutManagerHelper.getInstance().removeWorkoutChangeListener(workoutListener);
        StatsManager.getInstance().setListener(null); // prevent memory leaks
    }

    @Override
    public String getToolbarMode() {
        return "back_and_menu";
    }

    private List<WorkOutPlan> convertWorkoutsToPlans() {
        List<WorkOutPlan> plans = new ArrayList<>();
        List<Workout> workouts = WorkoutManagerHelper.getInstance().getUserWorkouts();

        for (Workout workout : workouts) {
            WorkOutPlan plan = new WorkOutPlan(
                    workout.getId(),
                    workout.getTitle() + " Plan",
                    Arrays.asList(workout)
            );
            plans.add(plan);
        }

        return plans;
    }
}
