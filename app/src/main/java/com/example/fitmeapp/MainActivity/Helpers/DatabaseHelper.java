package com.example.fitmeapp.MainActivity.Helpers;

import android.util.Log;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.fitmeapp.MainActivity.Models.Exercise;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DatabaseHelper {
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private FirebaseAuth auth = FirebaseAuth.getInstance();
    private static final String TAG = "DatabaseHelper";

    // Callbacks
    public interface DatabaseCallback {
        void onSuccess(String message, String firebaseId);
        void onFailure(String error);
    }

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onFailure(String error);
    }

    private String getCurrentUserId() {
        if (auth.getCurrentUser() == null) {
            Log.e(TAG, "User is not authenticated");
            return null;
        }
        return auth.getCurrentUser().getUid();
    }

    public void debugCheckFirestoreConnection() {
        String userId = getCurrentUserId();
        if (userId == null) {
            Log.e(TAG, "No user authenticated for debug check");
            return;
        }

        Log.d(TAG, "Debug: Checking Firestore connection for user: " + userId);

        // Test if we can write a simple document
        Map<String, Object> testData = new HashMap<>();
        testData.put("test", true);
        testData.put("timestamp", Timestamp.now());

        db.collection("users")
                .document(userId)
                .collection("debug")
                .document("connection_test")
                .set(testData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Firestore connection test: SUCCESS");
                    } else {
                        Log.e(TAG, "Firestore connection test: FAILED - " + task.getException().getMessage());
                    }
                });
    }
    // Save workout
    public void saveWorkout(Workout workout, DatabaseCallback callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onFailure("User not authenticated");
            return;
        }

        Map<String, Object> workoutData = convertWorkoutToMap(workout);

        if (workout.getFirebaseId() != null && !workout.getFirebaseId().isEmpty()) {
            // Update existing
            db.collection("users")
                    .document(userId)
                    .collection("workouts")
                    .document(workout.getFirebaseId())
                    .set(workoutData)
                    .addOnSuccessListener(aVoid -> callback.onSuccess("Workout updated successfully", workout.getFirebaseId()))
                    .addOnFailureListener(e -> callback.onFailure("Update failed: " + e.getMessage()));
        } else {
            // Create new
            db.collection("users")
                    .document(userId)
                    .collection("workouts")
                    .add(workoutData)
                    .addOnSuccessListener(docRef -> {
                        workout.setFirebaseId(docRef.getId());
                        callback.onSuccess("Workout saved successfully", docRef.getId());
                    })
                    .addOnFailureListener(e -> callback.onFailure("Save failed: " + e.getMessage()));

        }
    }

    public void getWorkouts(DatabaseHelper.DataCallback<List<Workout>> callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onFailure("User not authenticated");
            return;
        }

        db.collection("users")
                .document(userId)
                .collection("workouts")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Workout> workouts = new ArrayList<>();
                        if (task.getResult() != null && !task.getResult().isEmpty()) {
                            for (DocumentSnapshot document : task.getResult().getDocuments()) {
                                Workout workout = convertDocumentToWorkout(document);
                                if (workout != null) {
                                    workouts.add(workout);
                                }
                            }
                        }
                        callback.onSuccess(workouts);
                    } else {
                        callback.onFailure("Load failed: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
                    }
                });
    }

    public void deleteWorkout(String firebaseId, DatabaseCallback callback) {
        String userId = getCurrentUserId();
        if (userId == null) {
            callback.onFailure("User not authenticated");
            return;
        }

        db.collection("users")
                .document(userId)
                .collection("workouts")
                .document(firebaseId)
                .delete()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess("Workout deleted successfully", firebaseId);
                    } else {
                        callback.onFailure("Delete failed: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
                    }
                });
    }

    private Map<String, Object> convertWorkoutToMap(Workout workout) {
        Map<String, Object> workoutMap = new HashMap<>();
        workoutMap.put("title", workout.getTitle());
        workoutMap.put("category", workout.getCategory());
        workoutMap.put("muscleGroup", workout.getMuscleGroup());
        workoutMap.put("scheduleDate", workout.getScheduleDate() != null ? new Timestamp(workout.getScheduleDate()) : null);
        workoutMap.put("imageUrl", workout.getImageUrl());
        workoutMap.put("repeatWeekly", workout.isRepeatWeekly());
        workoutMap.put("repeatDays", new ArrayList<>(workout.getRepeatDays()));
        workoutMap.put("exercises", convertExercisesToMap(workout.getExercises()));
        workoutMap.put("createdAt", Timestamp.now());
        return workoutMap;
    }

    private List<Map<String, Object>> convertExercisesToMap(List<WorkoutExercises> exercises) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (exercises != null) {
            for (WorkoutExercises e : exercises) {
                Map<String, Object> map = new HashMap<>();
                map.put("name", e.getName());
                map.put("type", e.getType());
                map.put("timePerRep", e.getTimePerRep());
                map.put("muscle", e.getMuscle());
                map.put("equipment", e.getEquipment());
                map.put("difficulty", e.getDifficulty());
                map.put("instructions", e.getInstructions());
                map.put("reps", e.getReps());
                map.put("calories", e.getCalories());
                map.put("progress", e.getProgress());
                map.put("isResumed", e.isResumed());
                list.add(map);
            }
        }
        return list;
    }

    private Workout convertDocumentToWorkout(DocumentSnapshot doc) {
        try {
            Map<String, Object> data = doc.getData();
            if (data == null) return null;

            // --- Exercises ---
            List<WorkoutExercises> exercises = new ArrayList<>();
            Object exObj = data.get("exercises");
            if (exObj instanceof List) {
                for (Object o : (List<?>) exObj) {
                    if (o instanceof Map) {
                        Map<String, Object> map = (Map<String, Object>) o;
                        WorkoutExercises e = mapToExercise(map);
                        if (e != null) exercises.add(e);
                    }
                }
            }

            // --- Schedule date ---
            Date scheduleDate = null;
            Object dateObj = data.get("scheduleDate");
            if (dateObj instanceof Timestamp) scheduleDate = ((Timestamp) dateObj).toDate();

            // --- Create Workout object ---
            Workout workout = new Workout(
                    0, // local ID, optional
                    (String) data.get("title"),
                    (String) data.get("category"),
                    exercises,
                    scheduleDate,
                    (String) data.get("imageUrl")
            );

            workout.setFirebaseId(doc.getId()); // Firestore ID

            // --- Muscle group ---
            Object mg = data.get("muscleGroup");
            if (mg instanceof String) workout.setMuscleGroup((String) mg);

            // --- Repeat weekly ---
            Object rw = data.get("repeatWeekly");
            if (rw instanceof Boolean) workout.setRepeatWeekly((Boolean) rw);

            // --- Repeat days (new) ---
            Object rd = data.get("repeatDays");
            if (rd instanceof List) {
                List<?> daysList = (List<?>) rd;
                Set<Integer> repeatDays = new HashSet<>();
                for (Object d : daysList) {
                    if (d instanceof Long) {
                        repeatDays.add(((Long) d).intValue());
                    } else if (d instanceof Integer) {
                        repeatDays.add((Integer) d);
                    }
                }
                workout.setRepeatDays(repeatDays);
            }

            return workout;

        } catch (Exception e) {
            Log.e(TAG, "convertDocumentToWorkout error: " + e.getMessage());
            return null;
        }
    }


    private WorkoutExercises mapToExercise(Map<String, Object> map) {
        if (map == null) return null;

        int calories = map.get("calories") instanceof Long
                ? ((Long) map.get("calories")).intValue()
                : 0;
        int reps = map.get("reps") instanceof Long
                ? ((Long) map.get("reps")).intValue()
                : 10;

        int timePerRep = map.get("timePerRep") instanceof Long
                ? ((Long) map.get("timePerRep")).intValue()
                : 30;

        int progress = map.get("progress") instanceof Long
                ? ((Long) map.get("progress")).intValue()
                : 0;
        Exercise ex = new Exercise(
                0,
                (String) map.get("name"),
                (String) map.get("type"),
                (String) map.get("muscle"),
                (String) map.get("equipment"),
                (String) map.get("difficulty"),
                (String) map.get("instructions"),
                calories,
                reps,
                1
        );

        WorkoutExercises we = new WorkoutExercises(
                ex,
                reps,
                timePerRep,
                calories
        );

            we.setProgress(map.get("progress") instanceof Long ? ((Long) map.get("progress")).intValue() : 0);
            if (map.get("isResumed") instanceof Boolean && (Boolean) map.get("isResumed")) we.resume(); else we.pause();
            return we;
    }
}
