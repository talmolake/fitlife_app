package com.example.fitmeapp.SubActivities;

import static com.example.fitmeapp.MainActivity.Helpers.WorkoutParserHelper.findWorkoutByTitle;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.BaseActivity;
import com.example.fitmeapp.MainActivity.Adapters.ExerciseAdapter;
import com.example.fitmeapp.MainActivity.Adapters.WorkoutExercisesAdapter;
import com.example.fitmeapp.MainActivity.Helpers.ModalHelper;
import com.example.fitmeapp.MainActivity.Helpers.RecyclerViewHelper;
import com.example.fitmeapp.MainActivity.Helpers.StatsManager;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutExercisesGestureHelper;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutManagerHelper;
import com.example.fitmeapp.MainActivity.Interfaces.DeleteItemListener;
import com.example.fitmeapp.MainActivity.Interfaces.EditExerciseListener;
import com.example.fitmeapp.MainActivity.Interfaces.RoutineSwipeListener;
import com.example.fitmeapp.MainActivity.Interfaces.ToolbarModeProvider;
import com.example.fitmeapp.MainActivity.Interfaces.WorkoutExerciseListener;
import com.example.fitmeapp.MainActivity.Models.WorkOutPlan;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;
import com.example.fitmeapp.MainActivity.Models.WorkoutSummary;
import com.example.fitmeapp.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WorkoutDetailsActivity extends BaseActivity implements ToolbarModeProvider {

    private static final String EXTRA_WORKOUT_SUMMARY = "extra_workout_summary";
    private static final String SAVED_WORKOUT = "saved_workout";
    private static final int REQUEST_EXERCISE_TIMER = 1001;

    private TextView title, category, equipment, totalTime, exercisesCount;
    private RecyclerView addedExercisesRecycler;
    private ExerciseAdapter exerciseAdapter;
    private Workout workout;
    private WorkoutExercisesAdapter workoutExercisesAdapter;
    private List<WorkoutExercises> workoutExercisesList;

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save the current workout state
        outState.putSerializable(SAVED_WORKOUT, workout);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setChildLayout(R.layout.activity_workout_details);

        String mode = getToolbarMode();
        setupBaseToolBar();
        setupToolbarMode(mode);

        if (savedInstanceState != null && savedInstanceState.containsKey(SAVED_WORKOUT)) {
            workout = (Workout) savedInstanceState.getSerializable(SAVED_WORKOUT);
            Log.d("WORKOUT_DEBUG", "Restored workout from saved state");
        } else {
            WorkoutSummary summary = (WorkoutSummary) getIntent().getSerializableExtra(EXTRA_WORKOUT_SUMMARY);
            workout = WorkoutManagerHelper.getInstance().findWorkoutByTitle(summary.getTitle());
            Log.d("WORKOUT_DEBUG", "Loaded new workout from intent");
        }

        if (workout != null) {
            WorkoutManagerHelper manager = WorkoutManagerHelper.getInstance();
            StatsManager.getInstance().recalculateAllStats(manager.getUserWorkouts());
            List<WorkOutPlan> plans = WorkoutManagerHelper.getInstance().getUserPlans();


            if (plans.isEmpty()) {
                int newPlanId = 1;
                WorkOutPlan newPlan = new WorkOutPlan(newPlanId, "My Plan", new ArrayList<>());
                newPlan.getWorkouts().add(workout);
                manager.setUserPlans(Arrays.asList(newPlan));
            } else {
                boolean alreadyInPlan = false;
                for (WorkOutPlan p : plans) {
                    if (p.getWorkouts().contains(workout)) {
                        alreadyInPlan = true;
                        break;
                    }
                }
                if (!alreadyInPlan) {
                    int newPlanId = plans.get(plans.size() - 1).getId() + 1;
                    plans.get(0).getWorkouts().add(workout);
                }
               manager.setUserPlans(plans);
            }
            if (!manager.getUserWorkouts().contains(workout)) {
                manager.addWorkout(workout);
            }
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.workout_details), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        WorkoutExerciseListener workoutExerciseListener = new WorkoutExerciseListener() {
            @Override
            public void onEquipmentClicked(WorkoutExercises workoutExercises) {
                Toast.makeText(WorkoutDetailsActivity.this,
                        "Equipment: " + workoutExercises.getEquipment(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onInstructionsClicked(WorkoutExercises workoutExercises) {
                Toast.makeText(WorkoutDetailsActivity.this,
                        "Instructions: " + workoutExercises.getInstructions(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onProgressChanged(WorkoutExercises exercises, int progress) {
                exercises.setProgress(progress);
                updateWorkoutProgress();
                updateWorkoutProgressInPlans();
            }

            @Override
            public void onExerciseStarted(WorkoutExercises exercise, int position) {
                startExerciseTimer(position);
            }
        };

        View workoutCard = findViewById(R.id.workoutCard);

        ImageView workoutImage = workoutCard.findViewById(R.id.icon);
        category = workoutCard.findViewById(R.id.category);
        title = workoutCard.findViewById(R.id.title);
        equipment = workoutCard.findViewById(R.id.no_of_equipment_needed);
        totalTime = workoutCard.findViewById(R.id.time);
        exercisesCount = workoutCard.findViewById(R.id.no_of_exercises);

        // Get summary for initial UI setup
        WorkoutSummary summary = (WorkoutSummary) getIntent().getSerializableExtra(EXTRA_WORKOUT_SUMMARY);
        if (summary != null) {
            workoutImage.setImageResource(summary.getImageResource());
            title.setText(summary.getTitle());
            category.setText(summary.getCategory());
            totalTime.setText(summary.getTotalTime() + " s");
            exercisesCount.setText(summary.getExercisesCount() + " exercises");
            equipment.setText(summary.getEquipmentCount() + " equipment");
        }

        if (workout == null) {
            Toast.makeText(this, "Workout not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        updateWorkoutProgress();

        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);

        RecyclerView exerciseRecycler = findViewById(R.id.exerciseRecycler);
        workoutExercisesList = workout.getExercises();

        workoutExercisesAdapter = new WorkoutExercisesAdapter(workoutExercisesList, workoutExerciseListener);
        exerciseRecycler.setLayoutManager(layoutManager);
        exerciseRecycler.setAdapter(workoutExercisesAdapter);
        RecyclerViewHelper.setupRecyclerView(
                exerciseRecycler,
                workoutExercisesAdapter,
                this,
                false,
                1,
                false,
                null
        );

        WorkoutExercisesGestureHelper.routineSwipe(exerciseRecycler, this, new RoutineSwipeListener<Object>() {
            @Override
            public void onEditSwipe(int position) {
                WorkoutExercises workoutExercise = workoutExercisesList.get(position);
                ModalHelper.showEditWorkoutExerciseModal(WorkoutDetailsActivity.this, workoutExercise, new EditExerciseListener() {
                    @Override
                    public void onWorkoutExerciseEdited(WorkoutExercises workoutExercises) {
                        workoutExercisesAdapter.notifyItemChanged(position);
                        workout.setExercises(workoutExercisesList);
                        WorkoutManagerHelper.getInstance().updateWorkout(workout);
                        updateWorkoutCardUI();
                        updateWorkoutProgress();
                    }
                });
            }

            @Override
            public void onDeleteSwipe(int position) {
                WorkoutExercises workoutExercise = workoutExercisesList.get(position);
                ModalHelper.showDeleteModal(
                        WorkoutDetailsActivity.this, workoutExercise, new DeleteItemListener<WorkoutExercises>() {
                            @Override
                            public void onItemDeleted(WorkoutExercises item) {
                                workoutExercisesList.remove(position);
                                workoutExercisesAdapter.notifyItemRemoved(position);
                                workout.setExercises(workoutExercisesList);
                                updateWorkoutCardUI();
                                updateWorkoutProgress();
                            }
                        }
                );
            }
        });
    }

    private void startExerciseTimer(int position) {
        if (workout == null || workout.getExercises().isEmpty()) {
            Toast.makeText(this, "No exercises to start", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, ExerciseTimerActivity.class);
        intent.putExtra("exercises", new ArrayList<>(workout.getExercises()));
        intent.putExtra("current_index", position);
        startActivityForResult(intent, REQUEST_EXERCISE_TIMER);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d("SYNC_DEBUG", "onActivityResult called: " + requestCode + ", " + resultCode);

        if (requestCode == REQUEST_EXERCISE_TIMER && resultCode == RESULT_OK) {
            if (data != null && data.hasExtra("exercises")) {
                List<WorkoutExercises> updatedExercises = (List<WorkoutExercises>) data.getSerializableExtra("exercises");

                if (updatedExercises != null) {
                    Log.d("SYNC_DEBUG", "Received " + updatedExercises.size() + " updated exercises");

                    for (WorkoutExercises exercise : updatedExercises) {
                        Log.d("SYNC_DEBUG", exercise.getName() + " - Progress: " + exercise.getProgress() + "%");
                    }

                    // Update the workout
                    workout.setExercises(updatedExercises);
                    // Also update the local list used by adapter
                    workoutExercisesList.clear();
                    workoutExercisesList.addAll(updatedExercises);

                    workoutExercisesAdapter.notifyDataSetChanged();
                    updateWorkoutProgress();
                    updateWorkoutCardUI();

                    Toast.makeText(this, "Workout progress updated!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.d("SYNC_DEBUG", "No exercises data in intent");
            }
        } else {
            Log.d("SYNC_DEBUG", "Result not OK or wrong request code");
        }
    }

    private void updateWorkoutCardUI() {
        if (workout != null && title != null && category != null && equipment != null && totalTime != null && exercisesCount != null) {
            title.setText(workout.getTitle());
            category.setText(workout.getCategory());
            totalTime.setText(workout.getTotalTime() + " s");
            exercisesCount.setText(workout.getExercises().size() + " exercises");
            equipment.setText(workout.getEquipmentCount() + " equipment");

            View workoutCard = findViewById(R.id.workoutCard);
            ImageView workoutImage = workoutCard.findViewById(R.id.icon);
            int imageRes = getCategoryImage(workout.getCategory());
            workoutImage.setImageResource(imageRes);
        }
    }

    private int getCategoryImage(String category) {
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
    private void updateWorkoutProgress() {
        if (workout == null) return;

        TextView exercisesLeft = findViewById(R.id.exercises_left);
        TextView progressCircle = findViewById(R.id.progress_circle);

        int left = 0;
        int totalProgress = 0;

        for (WorkoutExercises exercise : workout.getExercises()) {
            if (exercise.getProgress() < 100) left++;
            totalProgress += exercise.getProgress();

            if (exercise.getProgress() == 100) {
                StatsManager.getInstance().exerciseCompleted(
                        exercise.getCalories(),
                        exercise.getActiveMinutes()
                );
            }
        }

        int progress = workout.getExercises().isEmpty() ? 0 : totalProgress / workout.getExercises().size();

        if (exercisesLeft != null) {
            exercisesLeft.setText(left + " exercises left");
        }
        if (progressCircle != null) {
            progressCircle.setText(progress + "%");
        }

        Log.d("WORKOUT_DEBUG", "Progress updated: " + progress + "%, Exercises left: " + left);
    }

    private void updateWorkoutProgressInPlans() {
        if (workout != null) {
            WorkoutManagerHelper.getInstance().updateWorkoutInPlan(workout);
        }
    }

    @Override
    public String getToolbarMode() {
        return "back_and_menu";
    }
}