package com.example.fitmeapp.AuthActivity;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.fitmeapp.MainActivity.Helpers.AuthHelper;
import com.example.fitmeapp.R;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;
import com.google.firebase.auth.FirebaseUser;

public class RegisterFragment extends Fragment {

    private static final int RC_GOOGLE_SIGN_IN = 1001;
    private AuthHelper authHelper;
    private TextInputEditText email, phone, password, confirmPassword;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view= inflater.inflate(R.layout.fragment_register, container, false);

        authHelper = new AuthHelper();
              
        email = view.findViewById(R.id.email);
        phone = view.findViewById(R.id.phone_number);
        password = view.findViewById(R.id.password);
        confirmPassword = view.findViewById(R.id.confirm_password);

        setUpClickListeners(view);

        return view;
    }

    private void setUpClickListeners(View view) {
        MaterialButton registerButton = view.findViewById(R.id.register);
        MaterialButton googleSignIn = view.findViewById(R.id.google_signin);
        MaterialButton facebookSignIn = view.findViewById(R.id.facebook_signin);
        MaterialTextView signInText = view.findViewById(R.id.sign_in);

        registerButton.setOnClickListener(v -> registerUser());

        googleSignIn.setOnClickListener(v -> startGoogleSignIn());

        // NAVIGATE TO LOGIN
        signInText.setOnClickListener(v -> {
            NavController navController = NavHostFragment.findNavController(this);
            navController.navigate(R.id.registration_to_login);
        });
    }

    private void startGoogleSignIn() {
        Intent signInIntent = authHelper.getGoogleSignInClient(requireActivity()).getSignInIntent();
        startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_GOOGLE_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null && account.getIdToken() != null) {
                    handleGoogleSignInResult(account.getIdToken());
                }
            } catch (ApiException e) {
                Toast.makeText(getActivity(), "Google sign-in failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void handleGoogleSignInResult(String idToken) {
        authHelper.handleGoogleSignIn(idToken, new AuthHelper.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                // Google sign-in successful, navigate to preferences
                Toast.makeText(requireContext(), "Google sign-in successful!", Toast.LENGTH_SHORT).show();

                NavController navController = NavHostFragment.findNavController(RegisterFragment.this);
                navController.navigate(R.id.registration_to_preference);
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(requireContext(), "Google sign-in failed: " + error, Toast.LENGTH_LONG).show();
            }
        });

    }

    private void registerUser() {

        String userEmail = email.getText().toString().trim();
        String userPhone = phone.getText().toString().trim();
        String userPassword = password.getText().toString().trim();
        String userConfirmPassword = confirmPassword.getText().toString().trim();

        if (validateInputs(userEmail, userPhone, userPassword, userConfirmPassword)) {
            // Show loading state
            MaterialButton registerButton = getView().findViewById(R.id.register);
            registerButton.setEnabled(false);
            registerButton.setText("Creating Account...");

            authHelper.register(userEmail, userPassword, userPhone, new AuthHelper.AuthCallback() {
                @Override
                public void onSuccess(FirebaseUser user) {
                    Toast.makeText(requireContext(), "Account created successfully!", Toast.LENGTH_SHORT).show();

                    NavController navController = NavHostFragment.findNavController(RegisterFragment.this);
                    navController.navigate(R.id.registration_to_preference);
                }

                @Override
                public void onFailure(String error) {
                    MaterialButton registerButton = getView().findViewById(R.id.register);
                    registerButton.setEnabled(true);
                    registerButton.setText("Sign Up");

                    Toast.makeText(requireContext(), "Registration failed: " + error, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private boolean validateInputs(String userEmail, String userPhone, String userPassword, String userConfirmPassword) {
        // Email validation
        if (userEmail.isEmpty()) {
            email.setError("Email is required");
            return false;
        }

        // Basic email format check
        if (!userEmail.contains("@") || !userEmail.contains(".")) {
            email.setError("Please enter a valid email");
            return false;
        }

        // Phone validation
        if (userPhone.isEmpty()) {
            phone.setError("Phone number is required");
            return false;
        }

        // Password validation
        if (userPassword.isEmpty()) {
            password.setError("Password is required");
            return false;
        }

        if (userPassword.length() < 6) {
            password.setError("Password must be at least 6 characters");
            return false;
        }

        // Confirm password validation
        if (userConfirmPassword.isEmpty()) {
            confirmPassword.setError("Please confirm your password");
            return false;
        }

        if (!userPassword.equals(userConfirmPassword)) {
            confirmPassword.setError("Passwords do not match");
            return false;
        }

        return true;
    }
}