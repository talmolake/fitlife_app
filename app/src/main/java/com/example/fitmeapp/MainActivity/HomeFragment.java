package com.example.fitmeapp.MainActivity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.provider.ContactsContract;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.fitmeapp.BaseActivity;
import com.example.fitmeapp.MainActivity.Adapters.ExerciseAdapter;
import com.example.fitmeapp.MainActivity.Adapters.QuickStatsAdapter;
import com.example.fitmeapp.MainActivity.Adapters.WorkoutItemAdapter;
import com.example.fitmeapp.MainActivity.Helpers.DelegationHelper;
import com.example.fitmeapp.MainActivity.Helpers.EmptyStateHelper;
import com.example.fitmeapp.MainActivity.Helpers.FilterHelper;
import com.example.fitmeapp.MainActivity.Helpers.ModalHelper;
import com.example.fitmeapp.MainActivity.Helpers.PermissionHelper;
import com.example.fitmeapp.MainActivity.Helpers.RecyclerViewHelper;
import com.example.fitmeapp.MainActivity.Helpers.StatsManager;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutItemGestureHelper;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutManagerHelper;
import com.example.fitmeapp.MainActivity.Interfaces.AddToWorkoutListener;
import com.example.fitmeapp.MainActivity.Interfaces.WorkoutItemSwipeListener;
import com.example.fitmeapp.MainActivity.Interfaces.WorkoutOptionListener;
import com.example.fitmeapp.MainActivity.Interfaces.ToolbarModeProvider;
import com.example.fitmeapp.MainActivity.Models.Exercise;
import com.example.fitmeapp.MainActivity.Models.QuickStats;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.R;
import com.example.fitmeapp.SubActivities.ExercisesActivity;
import com.example.fitmeapp.SubActivities.WorkoutDetailsActivity;
import com.example.fitmeapp.MainActivity.Helpers.ContactHelper;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

public class HomeFragment extends Fragment implements ToolbarModeProvider {

    public WorkoutItemAdapter workoutItemAdapter;
    private List<Workout> workoutList;
    private Workout selectedWorkoutToDelegate;
    private QuickStatsAdapter quickStatsAdapter;

    private static final int REQUEST_CONTACT_PICK_PERMISSION = 3002;
    private static final int REQUEST_CONTACT_PICK = 3003;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_home, container, false);

        StatsManager statsManager = StatsManager.getInstance();

        LinearLayout plans = rootView.findViewById(R.id.plan_buttons_container);
        String[] planTitles = {"All Workouts", "Cardio", "Yoga", "Pilates", "HIIT"};

        RecyclerView workouts = rootView.findViewById(R.id.workout_list);
        TextView emptyMessage = rootView.findViewById(R.id.emptyMessage);
        workoutList = WorkoutManagerHelper.getInstance().getUserWorkouts();
        workoutItemAdapter = new WorkoutItemAdapter(workoutList);
        workoutItemAdapter.setOnWorkoutClickListener(summary -> {
            Intent intent = new Intent(getContext(), WorkoutDetailsActivity.class);
            intent.putExtra("extra_workout_summary", summary);
            startActivity(intent);
        });
        RecyclerViewHelper.setupRecyclerView(workouts, workoutItemAdapter, getContext(), true, 1, true, null);
        EmptyStateHelper.setupEmptyState(workouts, emptyMessage, workoutItemAdapter);

        WorkoutItemGestureHelper.workoutSwipe(workouts, getContext(), new WorkoutItemSwipeListener() {
            @Override
            public void onEditSwipe(int position) {
                if (position < 0 || position >= workoutList.size()) return;
                Workout workout = workoutList.get(position);
                ModalHelper.showEditWorkoutItems(getContext(), workout, position, (updatedWorkout, ignored) -> {
                    WorkoutManagerHelper.getInstance().updateWorkout(updatedWorkout);
                    Toast.makeText(getContext(), "Workout updated!", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onDeleteSwipe(int position) {
                if (position < 0 || position >= workoutList.size()) return;
                Workout workoutToDelete = workoutList.get(position);
                ModalHelper.showDeleteModal(getContext(), workoutToDelete, item -> {
                    WorkoutManagerHelper.getInstance().deleteWorkout(item);
                    Toast.makeText(getContext(), "Workout deleted!", Toast.LENGTH_SHORT).show();
                });
            }
        });

        workoutItemAdapter.setOnWorkoutLongClickListener((workout, position) -> {
            ModalHelper.showWorkoutOptionsModal(getContext(), workout, position, new WorkoutOptionListener() {
                @Override
                public void onEditSelected(Workout workout, int pos) {
                    ModalHelper.showEditWorkoutItems(getContext(), workout, pos, (updatedWorkout, ignored) -> {
                        WorkoutManagerHelper.getInstance().updateWorkout(updatedWorkout);
                        Toast.makeText(getContext(), "Workout updated!", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onDeleteSelected(Workout workout, int pos) {
                    ModalHelper.showDeleteModal(getContext(), workout, item -> {
                        WorkoutManagerHelper.getInstance().deleteWorkout(item);
                        Toast.makeText(getContext(), "Workout deleted!", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onDelegateSelected(Workout workout, int pos) {
                    selectedWorkoutToDelegate = workout;
                    openContactsPicker();
                }
            });
        });

        FilterHelper.setupFilterButtons(plans, planTitles, workoutList,
                filteredWorkouts -> {
                    workoutItemAdapter.setWorkouts(filteredWorkouts);
                    workoutItemAdapter.notifyDataSetChanged();
                },
                (workout, title) -> {
                    if ("All Workouts".equals(title)) return true;
                    return workout.getCategory() != null && workout.getCategory().equalsIgnoreCase(title);
                }
        );

        RecyclerView quickStatistics = rootView.findViewById(R.id.stats_list);
        quickStatistics.setLayoutManager(new GridLayoutManager(getContext(), 2));
        quickStatsAdapter = new QuickStatsAdapter(statsManager.getQuickStatsList());
        RecyclerViewHelper.setupRecyclerView(quickStatistics, quickStatsAdapter, getContext(), true, 2, false, null);

        // Update Quick Stats dynamically when StatsManager changes
        statsManager.setListener((updatedQuickStats, achievements) -> {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (quickStatsAdapter != null) quickStatsAdapter.notifyDataSetChanged();
                });
            }
        });

        // exercises
        LinearLayout exerciseLevels = rootView.findViewById(R.id.levels);
        String[] levels = {"All", "Beginner", "Intermediate", "Advanced", "See More +"};

        RecyclerView exerciseRecycler = rootView.findViewById(R.id.exercises);
        List<Exercise> exerciseList = Arrays.asList(
                // 1. Squats
                new Exercise(1, "Bodyweight Squats", "Strength", "Lower Body", "None",
                        "Beginner",
                        "1. Stand with feet shoulder-width apart, toes slightly pointed out.\n" +
                                "2. Keep your chest up and back straight.\n" +
                                "3. Lower your body as if sitting in a chair, keeping knees behind toes.\n" +
                                "4. Go down until thighs are parallel to floor (or as low as comfortable).\n" +
                                "5. Push through heels to return to starting position.\n" +
                                "6. Engage core throughout the movement.",
                        90, 15, 3),

                // 2. Push-Ups
                new Exercise(2, "Push-Ups", "Strength", "Upper Body", "None",
                        "Intermediate",
                        "1. Start in plank position with hands slightly wider than shoulders.\n" +
                                "2. Keep body in straight line from head to heels.\n" +
                                "3. Lower chest toward floor, elbows at 45-degree angle.\n" +
                                "4. Push back up to starting position without sagging hips.\n" +
                                "5. Modify on knees if needed.\n" +
                                "6. Breathe in on way down, out on way up.",
                        75, 12, 3),

                // 3. Plank
                new Exercise(3, "Plank", "Core", "Full Body", "None",
                        "Beginner",
                        "1. Start on forearms and toes, elbows under shoulders.\n" +
                                "2. Keep body in straight line from head to heels.\n" +
                                "3. Engage core, glutes, and thighs.\n" +
                                "4. Don't let hips sag or rise too high.\n" +
                                "5. Keep neck neutral, looking at floor.\n" +
                                "6. Hold position without moving.",
                        60, 1, 3),

                // 4. Downward-Facing Dog
                new Exercise(4, "Downward-Facing Dog", "Yoga", "Full Body", "Yoga Mat",
                        "Beginner",
                        "1. Start on hands and knees (tabletop position).\n" +
                                "2. Tuck toes, lift hips up and back.\n" +
                                "3. Form an inverted V-shape with body.\n" +
                                "4. Press palms into mat, spread fingers wide.\n" +
                                "5. Keep knees slightly bent if hamstrings are tight.\n" +
                                "6. Hold for 5-8 breaths, relax neck.",
                        45, 1, 3),

                // 5. Lunges
                new Exercise(5, "Walking Lunges", "HIIT", "Lower Body", "None",
                        "Intermediate",
                        "1. Stand tall with feet together.\n" +
                                "2. Step forward with right leg, lower hips.\n" +
                                "3. Both knees should form 90-degree angles.\n" +
                                "4. Front knee stays above ankle, back knee hovers above floor.\n" +
                                "5. Push through front heel to stand, bring back foot forward.\n" +
                                "6. Alternate legs with each step.",
                        120, 10, 3),

                // 6. Mountain Climbers
                new Exercise(6, "Mountain Climbers", "HIIT", "Full Body", "None",
                        "Intermediate",
                        "1. Start in high plank position, hands under shoulders.\n" +
                                "2. Keep core engaged, body in straight line.\n" +
                                "3. Quickly drive right knee toward chest.\n" +
                                "4. Return right foot, immediately drive left knee toward chest.\n" +
                                "5. Alternate legs at a controlled pace.\n" +
                                "6. Maintain steady breathing pattern.",
                        60, 20, 3),
                // 7. Bicycle Crunches
                new Exercise(7, "Bicycle Crunches", "Core", "Abs", "None",
                        "Intermediate",
                        "1. Lie on back, hands behind head, elbows wide.\n" +
                                "2. Lift shoulders off mat, bring knees to 90 degrees.\n" +
                                "3. Extend right leg while twisting left elbow to right knee.\n" +
                                "4. Switch sides: left leg extends, right elbow to left knee.\n" +
                                "5. Keep lower back pressed into mat.\n" +
                                "6. Move in controlled, pedaling motion.",
                        90, 15, 3),

                // 8. Tricep Dips
                new Exercise(8, "Tricep Dips", "Strength", "Upper Body", "Chair/Bench",
                        "Beginner",
                        "1. Sit on edge of stable chair/bench, hands next to hips.\n" +
                                "2. Slide forward off chair, supporting weight with hands.\n" +
                                "3. Lower body by bending elbows to 90 degrees.\n" +
                                "4. Keep elbows pointing back, close to body.\n" +
                                "5. Push back up using triceps, not legs.\n" +
                                "6. Don't let shoulders roll forward.",
                        60, 10, 3),

                // 9. High Knees
                new Exercise(9, "High Knees", "Cardio", "Lower Body", "None",
                        "Beginner",
                        "1. Stand tall with feet hip-width apart.\n" +
                                "2. Run in place, driving knees toward chest.\n" +
                                "3. Pump arms opposite to legs for momentum.\n" +
                                "4. Land softly on balls of feet.\n" +
                                "5. Maintain quick, rhythmic pace.\n" +
                                "6. Keep core engaged, back straight.",
                        60, 30, 3),

                // 10. Cobra Pose
                new Exercise(10, "Cobra Pose", "Yoga", "Back", "Yoga Mat",
                        "Beginner",
                        "1. Lie face down, legs extended, tops of feet on mat.\n" +
                                "2. Place hands under shoulders, elbows close to body.\n" +
                                "3. Press tops of feet and thighs into mat.\n" +
                                "4. Inhale, lift chest off mat using back muscles.\n" +
                                "5. Keep elbows slightly bent, shoulders away from ears.\n" +
                                "6. Hold for 3-5 breaths, exhale to lower.",
                        30, 1, 3)
        );
        ExerciseAdapter exerciseAdapter = new ExerciseAdapter(exerciseList);
        RecyclerViewHelper.setupRecyclerView(exerciseRecycler, exerciseAdapter, getContext(), true, 1, false, null);

        exerciseAdapter.setOnExerciseAddClicked(exercise -> {
            ModalHelper.showAddToWorkoutModal(getContext(), exercise, workoutList, new AddToWorkoutListener() {
                @Override
                public void onWorkoutCreated(Workout workout) {}

                @Override
                public void onWorkoutUpdated(Workout workout, int position) {
                    WorkoutManagerHelper.getInstance().updateWorkout(workout);
                    workout.setExercises(workout.getExercises());
                    workoutList.set(position, workout);
                    workoutItemAdapter.notifyItemChanged(position);

                    Log.d("SYNC_DEBUG", "Workout updated - " +
                            workout.getExercises().size() + " exercises, " +
                            workout.getTotalTime() + " seconds, " +
                            workout.getEquipmentCount() + " equipment");
                }
            });
        });

        FilterHelper.setupFilterButtons(
                exerciseLevels,
                levels,
                exerciseList,
                filtered -> {
                    exerciseAdapter.setExercises(filtered);
                    exerciseAdapter.notifyDataSetChanged();
                },
                (exercise, level) -> {
                    if ("See More +".equals(level)) {
                        Intent intent = new Intent(getContext(), ExercisesActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        return false;
                    }
                    if ("All".equals(level)) return true;
                    return exercise.getDifficulty() != null && exercise.getDifficulty().equalsIgnoreCase(level);
                }
        );

        ImageButton addWorkoutButton = rootView.findViewById(R.id.addWorkoutButton);
        ScrollView scrollView = rootView.findViewById(R.id.home_scroll);
        addWorkoutButton.setOnClickListener(v -> scrollView.post(() -> scrollView.scrollTo(0, exerciseRecycler.getTop())));

        WorkoutManagerHelper.getInstance().addWorkoutChangeListener(workoutListener);

        return rootView;
    }

    private void openContactsPicker() {
        if (PermissionHelper.hasPermission(getActivity(), Manifest.permission.READ_CONTACTS)) {
            startContactPicker();
        } else {
            PermissionHelper.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, REQUEST_CONTACT_PICK_PERMISSION);
        }
    }

    private void startContactPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
        startActivityForResult(intent, REQUEST_CONTACT_PICK);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (workoutItemAdapter != null) workoutItemAdapter.notifyDataSetChanged();

        ((BaseActivity) requireActivity()).setSearchListener(query -> {
            List<Workout> filteredWorkouts = com.example.fitmeapp.MainActivity.Helpers.SearchHelper.search(
                    workoutList, query, workout -> workout.getTitle()
            );
            workoutItemAdapter.setWorkouts(filteredWorkouts);
            workoutItemAdapter.notifyDataSetChanged();
        });
    }

    private final Runnable workoutListener = () -> {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                if (workoutItemAdapter != null) workoutItemAdapter.notifyDataSetChanged();
                StatsManager.getInstance().recalculateAllStats(workoutList);
            });
        }
    };

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        WorkoutManagerHelper.getInstance().removeWorkoutChangeListener(workoutListener);
        StatsManager.getInstance().setListener(null);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CONTACT_PICK && resultCode == Activity.RESULT_OK && data != null) {
            Uri contactUri = data.getData();
            ContactHelper.DelegationContact contact = ContactHelper.getContactFromUri(getContext(), contactUri);
            if (contact == null || contact.phone == null || contact.phone.isEmpty()) {
                Toast.makeText(getContext(), "No phone number found for this contact", Toast.LENGTH_SHORT).show();
                return;
            }
            DelegationHelper.delegateWorkout(getContext(), selectedWorkoutToDelegate, contact);
        }
    }

    @Override
    public String getToolbarMode() {
        return "full";
    }
}
