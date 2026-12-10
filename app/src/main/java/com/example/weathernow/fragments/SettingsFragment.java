package com.example.weathernow.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.weathernow.MainActivity;
import com.example.weathernow.R;
import com.example.weathernow.BuildConfig;
import com.example.weathernow.databinding.FragmentSettingsBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SettingsFragment extends Fragment {
    private FragmentSettingsBinding binding;
    private android.content.SharedPreferences preferences;
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(
                inflater, container, false);
        preferences = requireContext().getSharedPreferences(
                "WeatherNowSettings",
                android.content.Context.MODE_PRIVATE
        );
        // App Version
        binding.appVersion.setText(
                getString(R.string.app_version, BuildConfig.VERSION_NAME)
        );
        // Display logged-in user's email
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) {
            binding.userEmail.setText(user.getEmail());
        } else {
            binding.userEmail.setText("No user signed in");
        }
        // Temperature Preference
        boolean isFahrenheit = preferences.getBoolean(
                "fahrenheit",
                false
        );
        binding.temperatureGroup.check(
                isFahrenheit
                        ? R.id.fahrenheitOption
                        : R.id.celsiusOption
        );
        binding.temperatureGroup.setOnCheckedChangeListener(
                (group, checkedId) -> {
                    boolean fahrenheit =
                            checkedId == R.id.fahrenheitOption;
                    preferences.edit()
                            .putBoolean("fahrenheit", fahrenheit)
                            .apply();
                    Toast.makeText(
                            requireContext(),
                            fahrenheit
                                    ? "Temperature set to Fahrenheit."
                                    : "Temperature set to Celsius.",
                            Toast.LENGTH_SHORT
                    ).show();
                });
        // Dark Mode Preference
        boolean darkMode = preferences.getBoolean(
                "darkMode",
                false
        );
        binding.darkModeSwitch.setChecked(darkMode);
        binding.darkModeSwitch.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    preferences.edit()
                            .putBoolean("darkMode", isChecked)
                            .apply();
                    androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                            isChecked
                                    ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
                                    : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
                    );
                });
        // Send Feedback
        binding.feedbackButton.setOnClickListener(view -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(
                    Uri.parse("mailto:support@weathernow.com")
            );
            emailIntent.putExtra(
                    Intent.EXTRA_SUBJECT,
                    "WeatherNow App Feedback"
            );
            try {
                startActivity(emailIntent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(
                        requireContext(),
                        "No email application found.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
        // View on GitHub
        binding.websiteButton.setOnClickListener(view -> {
            Intent websiteIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/Oluseyi21/WeatherNow")
            );
            try {
                startActivity(websiteIntent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(
                        requireContext(),
                        "No browser application found.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
        // Share App
        binding.shareButton.setOnClickListener(view -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(
                    Intent.EXTRA_TEXT,
                    "Check out WeatherNow, your personal city weather app!"
            );
            Intent chooser = Intent.createChooser(
                    shareIntent,
                    "Share WeatherNow"
            );
            try {
                startActivity(chooser);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(
                        requireContext(),
                        "No sharing application found.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
        // Sign Out
        binding.signOutButton.setOnClickListener(view -> {
            FirebaseAuth.getInstance().signOut();
            ((MainActivity) requireActivity())
                    .showLoginAfterSignOut();
        });
        return binding.getRoot();
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}