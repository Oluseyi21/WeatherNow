package com.example.weathernow.viewmodel;

import android.util.Patterns;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.weathernow.repository.AuthRepository;

public class AuthViewModel extends ViewModel {
    private final AuthRepository authRepository;
    private final MutableLiveData<String> authSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> authError = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    public AuthViewModel() {
        authRepository = new AuthRepository();
    }
    public LiveData<String> getAuthSuccess() {
        return authSuccess;
    }
    public LiveData<String> getAuthError() {
        return authError;
    }
    public LiveData<Boolean> getLoading() {
        return loading;
    }
    // Register a new account
    public void register(String email, String password, String confirmPassword) {
        email = email.trim();
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            authError.setValue("Please fill in all fields.");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            authError.setValue("Please enter a valid email address.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            authError.setValue("Passwords do not match.");
            return;
        }
        if (password.length() < 6) {
            authError.setValue("Password must contain at least 6 characters.");
            return;
        }
        authenticate(email, password, true);
    }
    // Sign in an existing account
    public void login(String email, String password) {
        email = email.trim();
        if (email.isEmpty() || password.isEmpty()) {
            authError.setValue("Please enter your email and password.");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            authError.setValue("Please enter a valid email address.");
            return;
        }
        authenticate(email, password, false);
    }
    // Communicate with AuthRepository
    private void authenticate(String email, String password, boolean isRegister) {
        authError.setValue(null);
        authSuccess.setValue(null);
        loading.setValue(true);
        AuthRepository.AuthCallback callback = new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String message) {
                loading.setValue(false);
                authSuccess.setValue(message);
            }
            @Override
            public void onError(String message) {
                loading.setValue(false);
                authError.setValue(message);
            }
        };
        if (isRegister) {
            authRepository.register(email, password, callback);
        } else {
            authRepository.signIn(email, password, callback);
        }
    }
    public void signOut() {
        authRepository.signOut();
    }
    public boolean isUserLoggedIn() {
        return authRepository.getCurrentUser() != null;
    }
    public String getCurrentUserEmail() {
        if (authRepository.getCurrentUser() != null) {
            return authRepository.getCurrentUser().getEmail();
        }
        return null;
    }
}