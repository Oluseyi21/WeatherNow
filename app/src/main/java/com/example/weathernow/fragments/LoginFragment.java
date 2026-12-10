package com.example.weathernow.fragments;

import com.example.weathernow.MainActivity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.weathernow.R;
import com.example.weathernow.databinding.FragmentLoginBinding;
import com.example.weathernow.viewmodel.AuthViewModel;

public class LoginFragment extends Fragment {
    private FragmentLoginBinding binding;
    private AuthViewModel authViewModel;
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this)
                .get(AuthViewModel.class);
        setupLoginButton();
        setupRegisterNavigation();
        observeAuthentication();
    }
    private void setupLoginButton() {
        binding.loginButton.setOnClickListener(v -> {
            String email = binding.loginEmailInput
                    .getText().toString().trim();
            String password = binding.loginPasswordInput
                    .getText().toString();
            authViewModel.login(email, password);
        });
    }
    private void setupRegisterNavigation() {
        binding.goToRegisterText.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new RegisterFragment())
                    .addToBackStack(null)
                    .commit();
        });
    }
    private void observeAuthentication() {
        authViewModel.getLoading().observe(
                getViewLifecycleOwner(), isLoading -> {
                    if (isLoading != null) {
                        binding.loginProgressBar.setVisibility(
                                isLoading ? View.VISIBLE : View.GONE);
                        binding.loginButton.setEnabled(!isLoading);
                    }
                });
        authViewModel.getAuthError().observe(
                getViewLifecycleOwner(), error -> {
                    if (error != null && !error.isEmpty()) {
                        binding.loginErrorText.setText(error);
                        binding.loginErrorText.setVisibility(View.VISIBLE);
                    } else {
                        binding.loginErrorText.setVisibility(View.GONE);
                    }
                });
        authViewModel.getAuthSuccess().observe(
                getViewLifecycleOwner(), success -> {
                    if ("login successful".equals(success)) {
                        ((MainActivity) requireActivity()).onAuthenticationSuccess();
                    }
                });
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
