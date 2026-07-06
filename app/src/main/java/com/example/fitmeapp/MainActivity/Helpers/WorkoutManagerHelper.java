package com.example.fitmeapp.MainActivity.Helpers;

import android.util.Log;
import com.example.fitmeapp.MainActivity.Models.WorkOutPlan;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class WorkoutManagerHelper {

    private static WorkoutManagerHelper instance;
    private static final String TAG = "WorkoutManagerHelper";

    private List<WorkOutPlan> userPlans = new ArrayList<>();
    private List<Workout> userWorkouts = new ArrayList<>();
    private final List<Runnable> workoutChangeListeners = new ArrayList<>();
    private DatabaseHelper dbHelper = new DatabaseHelper();

    private boolean isInitialized = false;
    private boolean isLoading = false;

    private WorkoutManagerHelper() {}

    public static WorkoutManagerHelper getInstance() {
        if (instance == null) instance = new WorkoutManagerHelper();
        return instance;
    }

    public void initialize() {
        if (isInitialized || isLoading) return;
        if (FirebaseAuth.getInstance().getCurrentUser() != null) loadWorkoutsFromFB();
    }

    private void loadWorkoutsFromFB() {
        isLoading = true;
        dbHelper.getWorkouts(new DatabaseHelper.DataCallback<List<Workout>>() {
            @Override
            public void onSuccess(List<Workout> workouts) {
                isLoading = false;
                isInitialized = true;
                userWorkouts.clear();
                userWorkouts.addAll(workouts);
                notifyWorkoutChanged();
                debugWorkouts();
            }

            @Override
            public void onFailure(String error) {
                isLoading = false;
                Log.e(TAG, "Load workouts failed: " + error);
            }
        });
    }

    public void addWorkout(Workout workout) {
        Log.d(TAG, "ADD WORKOUT CALLED: " + workout.getTitle());
        Log.d(TAG, "Workout details - Exercises: " +
                (workout.getExercises() != null ? workout.getExercises().size() : 0));

        userWorkouts.add(workout);
        notifyWorkoutChanged();

        Log.d(TAG, "Starting Firebase save for: " + workout.getTitle());
        dbHelper.saveWorkout(workout, new DatabaseHelper.DatabaseCallback() {
            @Override
            public void onSuccess(String message, String firebaseId) {
                workout.setFirebaseId(firebaseId);
                Log.d(TAG, "FIREBASE SAVE SUCCESS: " + workout.getTitle() + " | ID: " + firebaseId);
            }
            @Override
            public void onFailure(String error) {
                Log.e(TAG, "FIREBASE SAVE FAILED: " + error + " for workout: " + workout.getTitle());
            }
        });
    }
    public void updateWorkoutInPlan(Workout updatedWorkout) {
        for (WorkOutPlan plan : userPlans) {
            for (int i = 0; i < plan.getWorkouts().size(); i++) {
                if (plan.getWorkouts().get(i).getId() == updatedWorkout.getId()) {
                    plan.getWorkouts().set(i, updatedWorkout);
                    break;
                }
            }
        }
    }

    public void updateWorkout(Workout updatedWorkout) {
        boolean found = false;

        for (int i = 0; i < userWorkouts.size(); i++) {
            Workout w = userWorkouts.get(i);
            if (updatedWorkout.getFirebaseId() != null &&
                    updatedWorkout.getFirebaseId().equals(w.getFirebaseId())) {
                userWorkouts.set(i, updatedWorkout);
                found = true;
                break;
            }
        }

        if (!found) {
            // If firebaseId is null, it means the workout is new. Add it instead of updating
            if (updatedWorkout.getFirebaseId() == null) {
                Log.d(TAG, "Workout has no Firebase ID, adding as new: " + updatedWorkout.getTitle());
                addWorkout(updatedWorkout);
            } else {
                Log.w(TAG, "Workout not found for update: " + updatedWorkout.getTitle());
            }
            return;
        }

        notifyWorkoutChanged();
        // Save to Firebase
        dbHelper.saveWorkout(updatedWorkout, new DatabaseHelper.DatabaseCallback() {
            @Override
            public void onSuccess(String message, String firebaseId) {
                updatedWorkout.setFirebaseId(firebaseId);
                Log.d(TAG, "Workout updated: " + updatedWorkout.getTitle());
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "Failed to update workout: " + error);
            }
        });
    }


    // --- Delete workout safely ---
    public void deleteWorkout(Workout workout) {
        if (workout == null) return;

        boolean removed = false;
        if (workout.getFirebaseId() != null) {
            removed = userWorkouts.removeIf(w -> workout.getFirebaseId().equals(w.getFirebaseId()));
        }

        // Remove from plans
        for (WorkOutPlan plan : userPlans) {
            if (workout.getFirebaseId() != null) {
                plan.getWorkouts().removeIf(w -> workout.getFirebaseId().equals(w.getFirebaseId()));
            }
        }

        if (removed) notifyWorkoutChanged();

        // Remove from Firebase
        if (workout.getFirebaseId() != null) {
            dbHelper.deleteWorkout(workout.getFirebaseId(), new DatabaseHelper.DatabaseCallback() {
                @Override
                public void onSuccess(String message, String firebaseId) {
                    Log.d(TAG, "Workout deleted from Firebase: " + workout.getTitle());
                }

                @Override
                public void onFailure(String error) {
                    Log.e(TAG, "Failed to delete workout: " + error);
                }
            });
        }
    }




    public Workout findWorkoutByTitle(String title) {
        for (Workout w : userWorkouts) {
            if (w.getTitle().equalsIgnoreCase(title)) {
                return w;
            }
        }
        return null;
    }

    public List<Workout> getUserWorkouts() { return userWorkouts; }
    public List<WorkOutPlan> getUserPlans() { return userPlans; }
    public void setUserPlans(List<WorkOutPlan> plans) { userPlans = plans; notifyWorkoutChanged(); }

    public void addWorkoutChangeListener(Runnable listener) { workoutChangeListeners.add(listener); }
    public void removeWorkoutChangeListener(Runnable listener) { workoutChangeListeners.remove(listener); }

    private void notifyWorkoutChanged() { for (Runnable r : workoutChangeListeners) r.run(); }

    private void debugWorkouts() {
        Log.d(TAG, "Loaded workouts: " + userWorkouts.size());
        for (Workout w : userWorkouts) {
            Log.d(TAG, "Workout: " + w.getTitle() + " | FirebaseID: " + w.getFirebaseId());
        }
    }
}
