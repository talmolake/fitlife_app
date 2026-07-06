package com.example.fitmeapp.AuthActivity;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.fitmeapp.MainActivity.Helpers.AuthHelper;
import com.example.fitmeapp.MainActivity.MainPagesActivity;
import com.example.fitmeapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;
import com.google.firebase.auth.FirebaseUser;


public class LoginFragment extends Fragment {

    private static final int RC_GOOGLE_SIGN_IN = 1001;
    private static final String TAG = "LoginFragment";
    private AuthHelper authHelper;
    private TextInputEditText emailEditText, passwordEditText;
    private MaterialButton loginButton;
    private MaterialTextView signUpText;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        authHelper = new AuthHelper();

        emailEditText = view.findViewById(R.id.email);
        passwordEditText = view.findViewById(R.id.password);
        loginButton = view.findViewById(R.id.login);
        signUpText =view.findViewById(R.id.sign_in);

        setUpClickListeners(view);
        return view;
    }

    private void setUpClickListeners(View view) {
        loginButton.setOnClickListener(v -> handleLogin());

        signUpText.setOnClickListener(v->{
            NavController navController = NavHostFragment.findNavController(this);
            navController.navigate(R.id.login_to_registration);
        });
    }

    private void handleLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (validateInputs(email, password)) {
            // Show loading state
            loginButton.setEnabled(false);
            loginButton.setText("Logging in...");

            // Perform login
            authHelper.login(email, password, new AuthHelper.AuthCallback() {
                @Override
                public void onSuccess(FirebaseUser user) {
                    Log.d(TAG, "Login successful for user: " + user.getEmail());

                    navigateToMainPagesActivity();
                   }

                @Override
                public void onFailure(String error) {
                    Log.e(TAG, "Login failed: " + error);

                    // Reset button state
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");

                    // Show error message
                    Toast.makeText(requireContext(), "Login failed: " + error, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private boolean validateInputs(String email, String password) {
        boolean isValid = true;

        // Clear previous errors
        emailEditText.setError(null);
        passwordEditText.setError(null);

        if (email.isEmpty()) {
            emailEditText.setError("Email is required");
            isValid = false;
        } else if (!isValidEmail(email)) {
            emailEditText.setError("Please enter a valid email address");
            isValid = false;
        }

        if (password.isEmpty()) {
            passwordEditText.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            passwordEditText.setError("Password must be at least 6 characters");
            isValid = false;
        }

        return isValid;
    }

    private boolean isValidEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,4}";
        return email.matches(emailPattern);
    }

    private void navigateToMainPagesActivity() {
        try {
            Intent intent = new Intent(requireActivity(), MainPagesActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        } catch (Exception e) {
            Log.e(TAG, "Navigation error: " + e.getMessage());
            Toast.makeText(requireContext(), "Error navigating to main page", Toast.LENGTH_SHORT).show();
        }
    }

}