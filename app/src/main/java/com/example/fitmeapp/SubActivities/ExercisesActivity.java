package com.example.fitmeapp.SubActivities;

import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.BaseActivity;
import com.example.fitmeapp.MainActivity.Adapters.ExerciseAdapter;
import com.example.fitmeapp.MainActivity.Adapters.WorkoutItemAdapter;
import com.example.fitmeapp.MainActivity.Helpers.FilterHelper;
import com.example.fitmeapp.MainActivity.Helpers.GestureHelper;
import com.example.fitmeapp.MainActivity.Helpers.ModalHelper;
import com.example.fitmeapp.MainActivity.Helpers.RecyclerViewHelper;
import com.example.fitmeapp.MainActivity.Helpers.SearchHelper;
import com.example.fitmeapp.MainActivity.Helpers.WorkoutManagerHelper;
import com.example.fitmeapp.MainActivity.Interfaces.AddToWorkoutListener;
import com.example.fitmeapp.MainActivity.Interfaces.ToolbarModeProvider;
import com.example.fitmeapp.MainActivity.Models.Exercise;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ExercisesActivity extends BaseActivity implements ToolbarModeProvider {

    private RecyclerView exercisesRecyclerView;
    private ExerciseAdapter exerciseAdapter;

    private List<Exercise> exerciseList;
    private List<Exercise> currentFilteredList;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setChildLayout(R.layout.activity_exercises);

        setupBaseToolBar();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.exercises_activity), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

//        LinearLayout exerciseLevels = view.findViewById(R.id.levels);
//        String[] levels = {"All", "Beginner", "Intermediate", "Advanced", "See More +"};

        // Initialize RecyclerView
        exercisesRecyclerView = findViewById(R.id.exercises_list);
        exercisesRecyclerView.setLayoutManager(new GridLayoutManager(this, 1));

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
                        60, 1, 3), // 60 seconds hold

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
                        120, 10, 3), // 10 per leg

                // 6. Mountain Climbers
                new Exercise(6, "Mountain Climbers", "HIIT", "Full Body", "None",
                        "Intermediate",
                        "1. Start in high plank position, hands under shoulders.\n" +
                                "2. Keep core engaged, body in straight line.\n" +
                                "3. Quickly drive right knee toward chest.\n" +
                                "4. Return right foot, immediately drive left knee toward chest.\n" +
                                "5. Alternate legs at a controlled pace.\n" +
                                "6. Maintain steady breathing pattern.",
                        60, 20, 3), // 20 per side

                // 7. Bicycle Crunches
                new Exercise(7, "Bicycle Crunches", "Core", "Abs", "None",
                        "Intermediate",
                        "1. Lie on back, hands behind head, elbows wide.\n" +
                                "2. Lift shoulders off mat, bring knees to 90 degrees.\n" +
                                "3. Extend right leg while twisting left elbow to right knee.\n" +
                                "4. Switch sides: left leg extends, right elbow to left knee.\n" +
                                "5. Keep lower back pressed into mat.\n" +
                                "6. Move in controlled, pedaling motion.",
                        90, 15, 3), // 15 per side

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
                        60, 30, 3), // 30 seconds intervals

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

        currentFilteredList = new ArrayList<>(exerciseList);
        exerciseAdapter = new ExerciseAdapter(exerciseList);

        RecyclerViewHelper.setupRecyclerView(
                exercisesRecyclerView,
                exerciseAdapter,
                ExercisesActivity.this,
                true,
                1,
                false,
                null);
                    exerciseAdapter.setOnExerciseAddClicked(exercise ->{
                        ModalHelper.showAddToWorkoutModal(
                            ExercisesActivity.this,
                            exercise,
                            WorkoutManagerHelper.getInstance().getUserWorkouts(),
                            new AddToWorkoutListener() {
                                @Override
                                public void onWorkoutCreated(Workout workout) {
                                    Log.d("EXERCISES", "Workout added: " + workout.getId());
                                }
                                @Override
                                public void onWorkoutUpdated(Workout workout, int position) {
                                    Log.d("EXERCISES", "Workout updated: " + workout.getId());
                                }
                            }
                    );
                }
        );

    LinearLayout exerciseCategories = findViewById(R.id.buttons_container);
    String[] levels = {"All", "Beginner", "Intermediate", "Advanced"};

        FilterHelper.setupFilterButtons(exerciseCategories, levels, exerciseList,
    filtered -> {
        currentFilteredList.clear();
        currentFilteredList.addAll(filtered);
        exerciseAdapter.notifyDataSetChanged();
    },
            (exercise, level) -> {
        if ("All".equals(level)) return true;
        return exercise.getDifficulty() != null && exercise.getDifficulty().equalsIgnoreCase(level);
    }
        );

    // --- SEARCH FUNCTIONALITY ---
    setSearchListener(query -> {
        List<Exercise> filtered = SearchHelper.search(
                currentFilteredList,
                query,
                exercise -> exercise.getName()  // search by exercise name
        );
        exerciseAdapter.setExercises(filtered);
        exerciseAdapter.notifyDataSetChanged();
    });
}
    @Override
    public String getToolbarMode() {
        return "full";
    }
}
