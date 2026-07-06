package com.example.fitmeapp.MainActivity;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.fitmeapp.MainActivity.Helpers.ModalHelper;
import com.example.fitmeapp.MainActivity.Interfaces.ToolbarModeProvider;
import com.example.fitmeapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment implements ToolbarModeProvider {

        private TextView profileName, profileEmail, ageText, genderText, weightText;
        private LinearLayout tagsContainer;
        private ImageView editProfileButton;

        private FirebaseUser currentUser;
        private FirebaseFirestore db;

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container,
                                 Bundle savedInstanceState) {

            View view = inflater.inflate(R.layout.fragment_profile, container, false);

            // Bind top card views
            profileName = view.findViewById(R.id.profile_name);
            profileEmail = view.findViewById(R.id.profile_email);
            ageText = view.findViewById(R.id.age);
            genderText = view.findViewById(R.id.gender);
            weightText = view.findViewById(R.id.weight);
            editProfileButton = view.findViewById(R.id.edit_profile_button);
            editProfileButton.setOnClickListener(v -> openEditProfileDialog());

            currentUser = FirebaseAuth.getInstance().getCurrentUser();
            db = FirebaseFirestore.getInstance();

            loadUserProfile();

            return view;
        }

        private void loadUserProfile() {
            if (currentUser == null) return;

            String uid = currentUser.getUid();
            db.collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {

                            String username = documentSnapshot.getString("username");
                            String email = documentSnapshot.getString("email");
                            String gender = documentSnapshot.getString("gender");
                            Long age = documentSnapshot.getLong("age");
                            String weight = documentSnapshot.getString("weight");

                            String fitnessGoals = documentSnapshot.getString("fitnessGoals");
                            String preferredWorkouts = documentSnapshot.getString("preferredWorkouts");
                            Boolean allowNotifications = documentSnapshot.getBoolean("allowNotifications");
                            Boolean allowLocation = documentSnapshot.getBoolean("allowLocation");

                            profileName.setText(username != null ? username : "No name");
                            profileEmail.setText(email != null ? email : "No email");
                            ageText.setText(age != null ? "age: " + age : "age: N/A");
                            genderText.setText(gender != null ? "gender: " + gender : "gender: N/A");
                            weightText.setText(weight != null ? "weight: " + weight + "kg" : "weight: N/A");

                            if (tagsContainer != null) {
                                tagsContainer.removeAllViews();

                                if (fitnessGoals != null && !fitnessGoals.isEmpty()) {
                                    TextView tv = new TextView(getContext());
                                    tv.setText("Goals: " + fitnessGoals);
                                    tv.setTextSize(12f);
                                    tv.setPadding(8, 4, 8, 4);
                                    tagsContainer.addView(tv);
                                }

                                if (preferredWorkouts != null && !preferredWorkouts.isEmpty()) {
                                    TextView tv = new TextView(getContext());
                                    tv.setText("Pref: " + preferredWorkouts);
                                    tv.setTextSize(12f);
                                    tv.setPadding(8, 4, 8, 4);
                                    tagsContainer.addView(tv);
                                }
                            }

                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(requireContext(), "Failed to load profile: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    private void openEditProfileDialog() {
        ModalHelper modalHelper = new ModalHelper();

        modalHelper.showEditProfileDialog(
                requireContext(),
                profileName.getText().toString(),
                profileEmail.getText().toString(),
                ageText.getText().toString().replace("age: ", ""),
                weightText.getText().toString().replace("weight: ", ""),
                genderText.getText().toString().replace("gender: ", ""),
                (username, email, age, weight, gender) -> {
                    // Update UI after saving
                    profileName.setText(username);
                    profileEmail.setText(email);
                    ageText.setText("age: " + age);
                    weightText.setText("weight: " + weight + "kg");
                    genderText.setText("gender: " + gender);
                }
        );
    }
    @Override
    public String getToolbarMode() {
        return "back_and_menu";
    }
}