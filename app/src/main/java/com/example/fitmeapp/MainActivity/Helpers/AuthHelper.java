package com.example.fitmeapp.MainActivity.Helpers;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AuthHelper {
    private FirebaseAuth auth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(String error);
    }

    // SIMPLE EMAIL/PASSWORD LOGIN
    public void login(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                callback.onSuccess(auth.getCurrentUser());
            } else {
                callback.onFailure(task.getException().getMessage());
            }
        });
    }

    public void register(String email, String password, String phone, AuthCallback callback) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = auth.getCurrentUser();
                // Save user data to Firestore
                Map<String, Object> userData = new HashMap<>();
                userData.put("email", email);
                userData.put("phone", phone);
                userData.put("createdAt", System.currentTimeMillis());

                db.collection("users").document(user.getUid()).set(userData)
                        .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                        .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
            } else {
                callback.onFailure(task.getException().getMessage());
            }
        });
    }

    // Google Sign-In
    public GoogleSignInClient getGoogleSignInClient(android.app.Activity activity) {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("your-web-client-id-here")
                .requestEmail()
                .build();
        return GoogleSignIn.getClient(activity, gso);
    }

    public void handleGoogleSignIn(String idToken, AuthCallback callback) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = auth.getCurrentUser();
                db.collection("users").document(user.getUid()).get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                callback.onSuccess(user);
                            } else {
                                createUserFromGoogle(user, callback);
                            }
                        });
            } else {
                callback.onFailure(task.getException().getMessage());
            }
        });
    }

    private void createUserFromGoogle(FirebaseUser user, AuthCallback callback) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("email", user.getEmail());
        userData.put("name", user.getDisplayName());
        userData.put("signInMethod", "google");

        db.collection("users").document(user.getUid()).set(userData)
                .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void saveUserProfile(Map<String, Object> profileData, AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onFailure("User not authenticated");
            return;
        }

        db.collection("users").document(user.getUid())
                .update(profileData)
                .addOnSuccessListener(aVoid -> callback.onSuccess(user))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // GET USER PROFILE
    public void getUserProfile(FirebaseUser user, ProfileCallback callback) {
        if (user == null) {
            callback.onFailure("User not authenticated");
            return;
        }

        db.collection("users").document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        callback.onSuccess(documentSnapshot.getData());
                    } else {
                        callback.onFailure("Profile not found");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public interface ProfileCallback {
        void onSuccess(Map<String, Object> profileData);
        void onFailure(String error);
    }
}