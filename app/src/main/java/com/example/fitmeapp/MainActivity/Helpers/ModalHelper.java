package com.example.fitmeapp.MainActivity.Helpers;

import static androidx.core.content.ContentProviderCompat.requireContext;

import static java.security.AccessController.getContext;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitmeapp.MainActivity.Adapters.EquipmentAdapter;
import com.example.fitmeapp.MainActivity.Interfaces.AddToWorkoutListener;
import com.example.fitmeapp.MainActivity.Interfaces.DelegationCallback;
import com.example.fitmeapp.MainActivity.Interfaces.DeleteItemListener;
import com.example.fitmeapp.MainActivity.Interfaces.EditExerciseListener;
import com.example.fitmeapp.MainActivity.Interfaces.EditProfileCallback;
import com.example.fitmeapp.MainActivity.Interfaces.EditWorkoutListener;
import com.example.fitmeapp.MainActivity.Interfaces.WorkoutOptionListener;
import com.example.fitmeapp.MainActivity.Models.Exercise;
import com.example.fitmeapp.MainActivity.Models.WorkOutPlan;
import com.example.fitmeapp.MainActivity.Models.Workout;
import com.example.fitmeapp.MainActivity.Models.WorkoutExercises;
import com.example.fitmeapp.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import org.checkerframework.checker.units.qual.A;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ModalHelper {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();



    //Adding exercise to workout!!
    public static void showAddToWorkoutModal(
            Context context,
            Exercise exercise,
            List<Workout> existingWorkouts,
            AddToWorkoutListener listener
    ){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View modalView = LayoutInflater.from(context).inflate(R.layout.add_to_workout_popup, null);
        builder.setView(modalView);
        AlertDialog dialog = builder.create();

        AutoCompleteTextView workoutSelector = modalView.findViewById(R.id.workoutSelector);
        com.google.android.material.textfield.TextInputEditText exerciseName = modalView.findViewById(R.id.exerciseName);
        Spinner bodyFocus = modalView.findViewById(R.id.bodyFocus);
        Spinner category = modalView.findViewById(R.id.category);
        Spinner reps = modalView.findViewById(R.id.reps);
        Spinner time = modalView.findViewById(R.id.time);
        com.google.android.material.button.MaterialButton cancelBtn = modalView.findViewById(R.id.cancel_button);
        com.google.android.material.button.MaterialButton addBtn = modalView.findViewById(R.id.addBtn);

        exerciseName.setText(exercise.getName());

        // --- Workout Selector ---
        List<String> workoutList = new ArrayList<>();
        for (Workout w : existingWorkouts) workoutList.add(w.getTitle());
        ArrayAdapter<String> workoutAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_dropdown_item_1line, workoutList);
        workoutSelector.setAdapter(workoutAdapter);
        workoutSelector.setOnClickListener(v -> workoutSelector.showDropDown());

        // --- Body Focus ---
        List<String> bodyList = Arrays.asList("Full Body", "Upper Body", "Lower Body");
        ArrayAdapter<String> bodyAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, bodyList);
        bodyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        bodyFocus.setAdapter(bodyAdapter);
        // --- Category ---
        List<String> categoryList = new ArrayList<>(Arrays.asList("Cardio", "Yoga", "Pilates", "HIIT"));
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, categoryList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category.setAdapter(categoryAdapter);

        // --- Reps ---
        List<String> repsOptions = new ArrayList<>();
        for (int i=1;i<=50;i++) repsOptions.add(String.valueOf(i));
        ArrayAdapter<String> repsAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, repsOptions);
        repsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reps.setAdapter(repsAdapter);
        // --- Time per Rep ---
        List<String> timeOptions = new ArrayList<>();
        for (int i=5;i<=300;i+=5) timeOptions.add(String.valueOf(i));
        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, timeOptions);
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        time.setAdapter(timeAdapter);
        // --- Cancel Button ---
        cancelBtn.setOnClickListener(v -> dialog.dismiss());

        // --- Add to Workout ---
        addBtn.setOnClickListener(v -> {
            String wTitle = workoutSelector.getText().toString().trim();
            if (wTitle.isEmpty()) {
                Toast.makeText(context, "Please enter a workout name", Toast.LENGTH_SHORT).show();
                return;
            }
            String selectedCategory = categoryList.get(category.getSelectedItemPosition());
            int selectedReps = Integer.parseInt((String) reps.getSelectedItem());
            int selectedTime = Integer.parseInt((String) time.getSelectedItem());

            Workout workout = null;
            int workoutIndex = -1;

            // Check if workout already exists
            for (int i = 0; i < existingWorkouts.size(); i++) {
                if (existingWorkouts.get(i).getTitle().equalsIgnoreCase(wTitle)) {
                    workout = existingWorkouts.get(i);
                    workoutIndex = i;
                    break;
                }
            }

            if (workout != null) {
                boolean isDuplicate = checkForDuplicateExercise(workout, exercise.getName());
                if (isDuplicate) {
                    Toast.makeText(context,
                            "An exercise with the same name already exists in this workout!",
                            Toast.LENGTH_LONG).show();
                    return;
                }
            }

            WorkoutManagerHelper manager = WorkoutManagerHelper.getInstance();
            List<WorkOutPlan> userPlans = manager.getUserPlans();
            int newId = userPlans.size() > 0 ? userPlans.get(userPlans.size() - 1).getId() + 1 : 1;

            if (workout == null) {
                // Create new workout
                workout = new Workout(
                        newId,
                        wTitle,
                        selectedCategory,
                        new ArrayList<>(),
                        new Date(),
                        null
                );

                // Ensure a plan exists (first try to find one with the same name)
                WorkOutPlan plan = null;
                for (WorkOutPlan p : userPlans) {
                    if (p.getPlanName().equalsIgnoreCase(wTitle + " Plan")) {
                        plan = p;
                        break;
                    }
                }
                if (plan == null) {
                    int newWorkoutId = existingWorkouts.size() > 0
                            ? existingWorkouts.get(existingWorkouts.size() - 1).getId() + 1
                            : 1;
                    plan = new WorkOutPlan(newWorkoutId, wTitle + " Plan", new ArrayList<>());
                    userPlans.add(plan);
                }
                manager.setUserPlans(userPlans);

                // Add the exercise
                workout.getExercises().add(new WorkoutExercises(exercise, selectedReps, selectedTime, exercise.getCalories()));
                WorkoutManagerHelper.getInstance().addWorkout(workout);
                listener.onWorkoutCreated(workout);

            } else {
                WorkoutExercises converted = new WorkoutExercises(exercise, selectedReps, selectedTime, exercise.getCalories());
                workout.getExercises().add(converted);

                WorkoutManagerHelper.getInstance().updateWorkout(workout);
                listener.onWorkoutUpdated(workout, workoutIndex);
            }

            dialog.dismiss();
        });

        dialog.show();
    }
    private static boolean checkForDuplicateExercise(Workout workout, String exerciseName) {
        if (workout == null || workout.getExercises() == null) {
            return false;
        }

        String searchName = exerciseName.trim().toLowerCase();

        for (WorkoutExercises existingExercise : workout.getExercises()) {
            if (existingExercise.getName() != null &&
                    existingExercise.getName().toLowerCase().equals(searchName)) {
                return true;
            }
        }
        return false;
    }

    public static void showProgressDialog(Context context, WorkoutExercises exercises, SeekBar seekBar, int percent,  Runnable onProgressUpdated) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Confirm Update Progress");
        builder.setMessage("Set progress to " + percent + "% ?");

        builder.setPositiveButton("Yes", (dialog, which) -> {
            exercises.setProgress(percent);
            if (seekBar != null) {
                seekBar.setProgress(percent);   // update SeekBar visually
                if (onProgressUpdated != null) onProgressUpdated.run();
            }
        });

        builder.setNegativeButton("No", (dialog, which) -> {
            if (seekBar != null) {
                // Revert SeekBar to last confirmed progress
                seekBar.setProgress(exercises.getProgress());
            }
            dialog.dismiss();
        });

        builder.show();
    }

    public static void showInstructionsModal(Context context, WorkoutExercises exercise) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Instructions for " + exercise.getName());

        TextView instructionsView = new TextView(context);
        instructionsView.setPadding(32, 32, 32, 32);
        instructionsView.setText(exercise.getInstructions());

        builder.setView(instructionsView);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    public static void showEquipmentModal(Context context, WorkoutExercises exercise) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Equipment for " + exercise.getName());

        // Inflate RecyclerView for checklist
        View view = LayoutInflater.from(context).inflate(R.layout.equipments_checlist_popup, null);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewEquipment);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        List<String> equipmentList = Collections.singletonList(exercise.getEquipment());

        EquipmentAdapter adapter = new EquipmentAdapter(equipmentList);
        recyclerView.setAdapter(adapter);

        new AlertDialog.Builder(context)
                .setTitle("Equipment")
                .setView(view)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();

    }

    // Edit Exercise Modal
    public static void showEditWorkoutExerciseModal(
            Context context,
            WorkoutExercises workoutExercises,
            EditExerciseListener listener
    ){
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View modalView = LayoutInflater.from(context).inflate(R.layout.edit_exercise_popup, null);
        builder.setView(modalView);
        AlertDialog dialog = builder.create();

        TextView exerciseName = modalView.findViewById(R.id.exerciseName);
        EditText repsInput = modalView.findViewById(R.id.repsInput);
        EditText timeInput = modalView.findViewById(R.id.timeInput);
        EditText caloriesInput = modalView.findViewById(R.id.caloriesInput);
        Button saveBtn = modalView.findViewById(R.id.saveBtn);
        Button cancelBtn = modalView.findViewById(R.id.cancelBtn);

        // Set initial values
        exerciseName.setText(workoutExercises.getName());
        repsInput.setText(String.valueOf(workoutExercises.getReps()));
        timeInput.setText(String.valueOf(workoutExercises.getTimePerRep()));
        caloriesInput.setText(String.valueOf(workoutExercises.getCalories()));

        saveBtn.setOnClickListener(v -> {
            try {
                int reps = Integer.parseInt(repsInput.getText().toString().trim());
                int time = Integer.parseInt(timeInput.getText().toString().trim());
                int calories = Integer.parseInt(caloriesInput.getText().toString().trim());

                if (reps <= 0 || time <= 0 || calories < 0) {
                    Toast.makeText(context, "Please enter valid positive numbers", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Update the workoutExercises object
                workoutExercises.setReps(reps);
                workoutExercises.setTimePerRep(time);
                workoutExercises.setCalories(calories);

                if (listener != null) {
                    listener.onWorkoutExerciseEdited(workoutExercises);
                }

                // Close the modal
                dialog.dismiss();

            } catch (NumberFormatException e) {
                Toast.makeText(context, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            }
        });

        cancelBtn.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }


    public static void showEditWorkoutItems(
            Context context,
            Workout workout,
            int position,
            EditWorkoutListener listener
    ) {
        View modalView = LayoutInflater.from(context).inflate(R.layout.edit_workout_popup, null);

        TextInputEditText editName = modalView.findViewById(R.id.editWorkoutName);
        TextInputEditText editCategory = modalView.findViewById(R.id.editWorkoutCategory);
        Button btnCancel = modalView.findViewById(R.id.btnCancel);
        Button btnSave = modalView.findViewById(R.id.btnSave);
        DatePicker datePicker = modalView.findViewById(R.id.datePicker);
        Switch repeatSwitch = modalView.findViewById(R.id.repeatSwitch);
        CheckBox mon = modalView.findViewById(R.id.monCheck);
        CheckBox tue = modalView.findViewById(R.id.tueCheck);
        CheckBox wed = modalView.findViewById(R.id.wedCheck);
        CheckBox thu = modalView.findViewById(R.id.thuCheck);
        CheckBox fri = modalView.findViewById(R.id.friCheck);
        CheckBox sat = modalView.findViewById(R.id.satCheck);
        CheckBox sun = modalView.findViewById(R.id.sunCheck);

        editName.setText(workout.getTitle() != null ? workout.getTitle() : "");
        editCategory.setText(workout.getCategory() != null ? workout.getCategory() : "");

        if (workout.getScheduleDate() != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(workout.getScheduleDate());
            datePicker.updateDate(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        }

        repeatSwitch.setChecked(workout.isRepeatWeekly());
        Set<Integer> repeatDays = workout.getRepeatDays();
        mon.setChecked(repeatDays.contains(Calendar.MONDAY));
        tue.setChecked(repeatDays.contains(Calendar.TUESDAY));
        wed.setChecked(repeatDays.contains(Calendar.WEDNESDAY));
        thu.setChecked(repeatDays.contains(Calendar.THURSDAY));
        fri.setChecked(repeatDays.contains(Calendar.FRIDAY));
        sat.setChecked(repeatDays.contains(Calendar.SATURDAY));
        sun.setChecked(repeatDays.contains(Calendar.SUNDAY));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(modalView)
                .setCancelable(true)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String newName = editName.getText().toString().trim();
            String newCategory = editCategory.getText().toString().trim();

            if (newName.isEmpty()) {
                editName.setError("Workout name cannot be empty");
                return;
            }

            workout.setTitle(newName);
            workout.setCategory(newCategory);

            // Save selected date from DatePicker
            Calendar cal = Calendar.getInstance();
            cal.set(datePicker.getYear(), datePicker.getMonth(), datePicker.getDayOfMonth());
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            workout.setScheduleDate(cal.getTime());

            boolean repeat = repeatSwitch.isChecked();
            workout.setRepeatWeekly(repeat);

            Set<Integer> newRepeatDays = new HashSet<>();
            if (repeat) {
                if (mon.isChecked()) newRepeatDays.add(Calendar.MONDAY);
                if (tue.isChecked()) newRepeatDays.add(Calendar.TUESDAY);
                if (wed.isChecked()) newRepeatDays.add(Calendar.WEDNESDAY);
                if (thu.isChecked()) newRepeatDays.add(Calendar.THURSDAY);
                if (fri.isChecked()) newRepeatDays.add(Calendar.FRIDAY);
                if (sat.isChecked()) newRepeatDays.add(Calendar.SATURDAY);
                if (sun.isChecked()) newRepeatDays.add(Calendar.SUNDAY);
            }
            workout.setRepeatDays(newRepeatDays);

            listener.onWorkoutItemEdited(workout, position);
            dialog.dismiss();
        });

        dialog.show();
    }


    public static <T> void showDeleteModal(Context context, T item, DeleteItemListener<T> listener) {
        String itemName = "";
        String itemType = "";

        if (item instanceof Exercise) {
            itemName = ((Exercise) item).getName();
            itemType = "Exercise";
        } else if (item instanceof Workout) {
            itemName = ((Workout) item).getTitle();
            itemType = "Workout";
        }

        // Create a Dialog instead of BottomSheetDialog
        Dialog dialog = new Dialog(context);
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.delete_confirmation_modal, null);

        // Update the text
        TextView title = dialogView.findViewById(R.id.delete_title);
        TextView message = dialogView.findViewById(R.id.delete_message);
        MaterialButton cancelBtn = dialogView.findViewById(R.id.cancel_delete_btn);
        MaterialButton confirmBtn = dialogView.findViewById(R.id.confirm_delete_btn);

        title.setText("Delete " + itemType + "?");
        message.setText("Are you sure you want to delete \"" + itemName + "\"? This action cannot be undone.");

        dialog.setContentView(dialogView);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        // Button listeners
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        confirmBtn.setOnClickListener(v -> {
            listener.onItemDeleted(item);
            dialog.dismiss();
        });

        dialog.show();
    }

    public static void showWorkoutOptionsModal(Context context, Workout workout, int position, WorkoutOptionListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View modalView = LayoutInflater.from(context).inflate(R.layout.workouts_options_pop_up, null);
        builder.setView(modalView);

        Button editBtn = modalView.findViewById(R.id.editBtn);
        Button deleteBtn = modalView.findViewById(R.id.deleteBtn);
        Button delegateBtn = modalView.findViewById(R.id.delegateBtn);

        AlertDialog dialog = builder.create();

        editBtn.setOnClickListener(v -> {
            if (listener != null) listener.onEditSelected(workout, position);
            dialog.dismiss();
        });

        deleteBtn.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteSelected(workout, position);
            dialog.dismiss();
        });

        delegateBtn.setOnClickListener(v -> {
            if (listener != null) listener.onDelegateSelected(workout, position);
            dialog.dismiss();
        });

        dialog.show();
    }

    public static void showDelegationConfirmation(
            Context context,
            String contactName,
            String phone,
            Workout workout,
            DelegationCallback callback
    ) {
        new AlertDialog.Builder(context)
                .setTitle("Confirm Delegation")
                .setMessage("Delegate this workout to " + contactName + "?")
                .setPositiveButton("Yes", (dialog, which) -> callback.onConfirm())
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void showEditProfileDialog(Context context,
                                      String currentUsername,
                                      String currentEmail,
                                      String currentAge,
                                      String currentWeight,
                                      String currentGender,
                                      EditProfileCallback callback) {

        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.edit_profile);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextInputEditText etUsername = dialog.findViewById(R.id.edit_username);
        TextInputEditText etEmail = dialog.findViewById(R.id.edit_email);
        Spinner spinnerAge = dialog.findViewById(R.id.spinner_age);
        Spinner spinnerWeight = dialog.findViewById(R.id.spinner_weight);
        Spinner spinnerGender = dialog.findViewById(R.id.spinner_gender);
        MaterialButton btnSave = dialog.findViewById(R.id.save_profile_btn);

        // Pre-fill username and email
        etUsername.setText(currentUsername);
        etEmail.setText(currentEmail);

        // Spinner options
        List<String> ageOptions = new ArrayList<>();
        for (int i = 13; i <= 100; i++) ageOptions.add(String.valueOf(i));
        ArrayAdapter<String> ageAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, ageOptions);
        ageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAge.setAdapter(ageAdapter);
        spinnerAge.setSelection(ageOptions.indexOf(currentAge));

        List<String> weightOptions = new ArrayList<>();
        for (int i = 30; i <= 200; i++) weightOptions.add(String.valueOf(i));
        ArrayAdapter<String> weightAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, weightOptions);
        weightAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerWeight.setAdapter(weightAdapter);
        spinnerWeight.setSelection(weightOptions.indexOf(currentWeight));

        List<String> genderOptions = Arrays.asList("Male", "Female", "Other");
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, genderOptions);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);
        spinnerGender.setSelection(genderOptions.indexOf(currentGender));

        btnSave.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String age = spinnerAge.getSelectedItem().toString();
            String weight = spinnerWeight.getSelectedItem().toString();
            String gender = spinnerGender.getSelectedItem().toString();

            if (username.isEmpty() || email.isEmpty()) {
                Toast.makeText(context, "Username and email are required", Toast.LENGTH_SHORT).show();
                return;
            }

            // Firestore update example
            FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                db.collection("users")
                        .document(user.getUid())
                        .update(
                                "username", username,
                                "email", email,
                                "age", Integer.parseInt(age),
                                "weight", weight,
                                "gender", gender
                        ).addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show();
                            if (callback != null) {
                                callback.onProfileUpdated(username, email, age, weight, gender);
                            }
                            dialog.dismiss();
                        }).addOnFailureListener(e -> {
                            Toast.makeText(context, "Failed to update profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
            }
        });

        dialog.show();
    }

    public static void showLogoutConfirmation(
            @NonNull Context context,
            @NonNull LogoutConfirmationListener listener
    ) {
        // Inflate the logout confirmation dialog layout
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.logout_confirmation_pop_up, null);

        // Get references to UI elements
        TextView title = dialogView.findViewById(R.id.logout_title);
        TextView message = dialogView.findViewById(R.id.logout_message);
        MaterialButton cancelBtn = dialogView.findViewById(R.id.cancel_logout_btn);
        MaterialButton confirmBtn = dialogView.findViewById(R.id.confirm_logout_btn);

        // Create Dialog
        Dialog dialog = new Dialog(context);
        dialog.setContentView(dialogView);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        );

        // Set up button click listeners
        cancelBtn.setOnClickListener(v -> dialog.dismiss());

        confirmBtn.setOnClickListener(v -> {
            listener.onLogoutConfirmed();
            dialog.dismiss();
        });

        // Show the dialog
        dialog.show();
    }

    public interface LogoutConfirmationListener {
        void onLogoutConfirmed();
    }
}





