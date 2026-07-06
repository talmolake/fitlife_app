package com.example.fitmeapp.AuthActivity;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import com.example.fitmeapp.MainActivity.Helpers.AuthHelper;
import com.example.fitmeapp.MainActivity.MainPagesActivity;
import com.example.fitmeapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseUser;
import java.util.HashMap;
import java.util.Map;

public class PreferenceFragment extends Fragment {

    private AuthHelper authHelper;
    private TextInputEditText usernameEditText;
    private Spinner spinnerGender, spinnerAge, spinnerWeight, spinnerFitnessGoals, spinnerPreferredWorkouts;
    private MaterialCheckBox cbNotifications, cbLocation;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_preference, container, false);

        authHelper = new AuthHelper();

        usernameEditText = view.findViewById(R.id.username);
        spinnerGender = view.findViewById(R.id.spinner_gender);
        spinnerAge = view.findViewById(R.id.spinner_age);
        spinnerWeight = view.findViewById(R.id.spinner_weight);
        spinnerFitnessGoals = view.findViewById(R.id.spinner_fitness_goals);
        spinnerPreferredWorkouts = view.findViewById(R.id.spinner_preferred_workouts);
        cbNotifications = view.findViewById(R.id.notif_check);
        cbLocation = view.findViewById(R.id.location_check);

        setupSpinners();

        MaterialButton proceedButton = view.findViewById(R.id.proceed);
        proceedButton.setOnClickListener(v -> savePreferences());

        return view;
    }

    private void setupSpinners() {
        String[] genders = {"Select gender", "Male", "Female", "Other"};
        spinnerGender.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, genders));

        String[] ages = new String[88];
        ages[0] = "Select age";
        for (int i = 1; i < ages.length; i++) ages[i] = String.valueOf(12 + i);
        spinnerAge.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, ages));

        String[] weights = new String[271];
        weights[0] = "Select weight";
        for (int i = 1; i < weights.length; i++) weights[i] = String.valueOf(29 + i);
        spinnerWeight.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, weights));

        String[] fitnessGoals = {"Select goal", "Muscle gain", "Fat loss", "Strength", "Flexibility",};
        spinnerFitnessGoals.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, fitnessGoals));

        String[] preferredWorkouts = {"Select workout", "Cardio", "Strength", "Yoga", "HIIT", "Pilates"};
        spinnerPreferredWorkouts.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, preferredWorkouts));
    }

    private void savePreferences() {
        String username = usernameEditText.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem().toString();
        String age = spinnerAge.getSelectedItem().toString();
        String weight = spinnerWeight.getSelectedItem().toString();
        String fitnessGoals = spinnerFitnessGoals.getSelectedItem().toString();
        String preferredWorkouts = spinnerPreferredWorkouts.getSelectedItem().toString();
        boolean allowNotifications = cbNotifications.isChecked();
        boolean allowLocation = cbLocation.isChecked();

        if (!validatePreferences(username, gender, age, weight, fitnessGoals, preferredWorkouts)) return;

        MaterialButton proceedButton = getView().findViewById(R.id.proceed);
        proceedButton.setEnabled(false);
        proceedButton.setText("Saving...");

        Map<String, Object> profileData = new HashMap<>();
        profileData.put("username", username);
        profileData.put("gender", gender);
        profileData.put("age", Integer.parseInt(age));
        profileData.put("weight", weight);
        profileData.put("fitnessGoals", fitnessGoals);
        profileData.put("preferredWorkouts", preferredWorkouts);
        profileData.put("allowNotifications", allowNotifications);
        profileData.put("allowLocation", allowLocation);
        profileData.put("profileCompleted", true);

        authHelper.saveUserProfile(profileData, new AuthHelper.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                Toast.makeText(requireContext(), "Preferences saved successfully!", Toast.LENGTH_SHORT).show();
                navigateToMainActivity();
            }

            @Override
            public void onFailure(String error) {
                proceedButton.setEnabled(true);
                proceedButton.setText("Proceed");
                Toast.makeText(requireContext(), "Failed to save preferences: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean validatePreferences(String username, String gender, String age, String weight,
                                        String fitnessGoals, String preferredWorkouts) {
        if (username.isEmpty()) { usernameEditText.setError("Username is required"); return false; }
        if (gender.equals("Select gender")) { Toast.makeText(requireContext(), "Please select gender", Toast.LENGTH_SHORT).show(); return false; }
        if (age.equals("Select age")) { Toast.makeText(requireContext(), "Please select age", Toast.LENGTH_SHORT).show(); return false; }
        if (weight.equals("Select weight")) { Toast.makeText(requireContext(), "Please select weight", Toast.LENGTH_SHORT).show(); return false; }
        if (fitnessGoals.equals("Select goal")) { Toast.makeText(requireContext(), "Please select fitness goal", Toast.LENGTH_SHORT).show(); return false; }
        if (preferredWorkouts.equals("Select workout")) { Toast.makeText(requireContext(), "Please select preferred workout", Toast.LENGTH_SHORT).show(); return false; }
        return true;
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(getActivity(), MainPagesActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }
}
