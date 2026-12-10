package com.example.weathernow.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.FirebaseNetworkException;

public class AuthRepository {
    private final FirebaseAuth firebaseAuth;
    public AuthRepository() {
        firebaseAuth = FirebaseAuth.getInstance();
    }
    public interface AuthCallback {
        void onSuccess(String message);
        void onError(String message);
    }
    // Register a new user
    public void register(String email, String password, AuthCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess("new account provisioned");
                    } else {
                        callback.onError(getFriendlyError(task.getException()));
                    }
                });
    }
    // Sign in an existing user
    public void signIn(String email, String password, AuthCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess("login successful");
                    } else {
                        callback.onError(getFriendlyError(task.getException()));
                    }
                });
    }
    // Sign out the current user
    public void signOut() {
        firebaseAuth.signOut();
    }
    // Get the currently signed-in user
    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }
    // Convert Firebase errors into friendly messages
    private String getFriendlyError(Exception exception) {
        if (exception instanceof FirebaseAuthWeakPasswordException) {
            return "Password is too weak. Please choose a stronger password.";
        }
        if (exception instanceof FirebaseAuthUserCollisionException) {
            return "An account with this email already exists.";
        }
        if (exception instanceof FirebaseAuthInvalidUserException ||
                exception instanceof FirebaseAuthInvalidCredentialsException) {
            return "Invalid email or password. Please check your details.";
        }
        if (exception instanceof FirebaseNetworkException) {
            return "Network error. Please check your internet connection.";
        }
        return "Something went wrong. Please try again.";
    }
}
