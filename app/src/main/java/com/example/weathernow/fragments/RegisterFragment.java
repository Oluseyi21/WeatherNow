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
import com.example.weathernow.databinding.FragmentRegisterBinding;
import com.example.weathernow.viewmodel.AuthViewModel;

public class RegisterFragment extends Fragment {
    private FragmentRegisterBinding binding;
    private AuthViewModel authViewModel;
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this)
                .get(AuthViewModel.class);
        setupRegisterButton();
        setupLoginNavigation();
        observeAuthentication();
    }
    private void setupRegisterButton() {
        binding.registerButton.setOnClickListener(v -> {
            String email = binding.registerEmailInput
                    .getText().toString().trim();
            String password = binding.registerPasswordInput
                    .getText().toString();
            String confirmPassword = binding.registerConfirmPasswordInput
                    .getText().toString();
            authViewModel.register(email, password, confirmPassword);
        });
    }
    private void setupLoginNavigation() {
        binding.goToLoginText.setOnClickListener(v -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new LoginFragment())
                    .addToBackStack(null)
                    .commit();
        });
    }
    private void observeAuthentication() {
        authViewModel.getLoading().observe(
                getViewLifecycleOwner(), isLoading -> {
                    if (isLoading != null) {
                        binding.registerProgressBar.setVisibility(
                                isLoading ? View.VISIBLE : View.GONE);
                        binding.registerButton.setEnabled(!isLoading);
                    }
                });
        authViewModel.getAuthError().observe(
                getViewLifecycleOwner(), error -> {
                    if (error != null && !error.isEmpty()) {
                        binding.registerErrorText.setText(error);
                        binding.registerErrorText.setVisibility(View.VISIBLE);
                    } else {
                        binding.registerErrorText.setVisibility(View.GONE);
                    }
                });
        authViewModel.getAuthSuccess().observe(
                getViewLifecycleOwner(), success -> {
                    if ("new account provisioned".equals(success)) {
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
