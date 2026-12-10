package com.example.weathernow.fragments;

import com.example.weathernow.model.SavedLocation;
import com.example.weathernow.model.Weather;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.weathernow.MainActivity;
import com.example.weathernow.R;
import com.example.weathernow.databinding.FragmentWeatherDetailBinding;
import com.example.weathernow.viewmodel.SavedLocationViewModel;
import com.example.weathernow.viewmodel.WeatherViewModel;

public class WeatherDetailFragment extends Fragment {
    private static final String TAG = "WeatherDetailFragment";
    private FragmentWeatherDetailBinding binding;
    private WeatherViewModel weatherViewModel;
    private SavedLocationViewModel savedLocationViewModel;
    private boolean isBookmarked = false;
    private boolean pendingSave = false;
    private String selectedCity;
    private String selectedCountry = "";
    private String savedLocationId = null;
    private double selectedLatitude;
    private double selectedLongitude;
    public static WeatherDetailFragment newInstance(
            String city,
            String region,
            double latitude,
            double longitude) {
        WeatherDetailFragment fragment = new WeatherDetailFragment();
        Bundle args = new Bundle();
        args.putString("city", city);
        args.putString("region", region);
        args.putDouble("latitude", latitude);
        args.putDouble("longitude", longitude);
        fragment.setArguments(args);
        return fragment;
    }
    public static WeatherDetailFragment newInstance(
            String city, String region, String weather) {
        WeatherDetailFragment fragment = new WeatherDetailFragment();
        Bundle args = new Bundle();
        args.putString("city", city);
        args.putString("region", region);
        args.putString("weather", weather);
        fragment.setArguments(args);
        return fragment;
    }
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentWeatherDetailBinding.inflate(
                inflater, container, false);
        ((MainActivity) requireActivity()).setDetailMode(true);
        binding.weatherContent.setVisibility(View.GONE);
        Bundle args = getArguments();
        if (args != null) {
            selectedCity = args.getString("city", "");
            String region = args.getString("region", "");
            binding.detailCityName.setText(selectedCity);
            binding.detailCityRegion.setText(region);
            selectedLatitude = args.getDouble("latitude");
            selectedLongitude = args.getDouble("longitude");
        }
        savedLocationViewModel = new ViewModelProvider(this)
                .get(SavedLocationViewModel.class);
        updateBookmarkIcon();
        binding.backButton.setOnClickListener(view ->
                getParentFragmentManager().popBackStack());
        binding.bookmarkButton.setOnClickListener(view -> {
            if (selectedCity == null || selectedCity.isEmpty()
                    || selectedCountry == null || selectedCountry.isEmpty()) {
                Toast.makeText(
                        requireContext(),
                        "Weather location is still loading.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            if (isBookmarked) {
                if (savedLocationId != null) {
                    pendingSave = false;
                    savedLocationViewModel.deleteLocation(savedLocationId);
                }
            } else {
                pendingSave = true;
                SavedLocation location = new SavedLocation(
                        selectedCity,
                        selectedCountry,
                        selectedLatitude,
                        selectedLongitude
                );
                savedLocationViewModel.saveLocation(location);
            }
        });
        return binding.getRoot();
    }
    private void updateBookmarkIcon() {
        if (binding == null) {
            return;
        }
        if (isBookmarked) {
            binding.bookmarkButton.setImageResource(
                    R.drawable.ic_bookmark_filled);
        } else {
            binding.bookmarkButton.setImageResource(
                    R.drawable.ic_bookmark_outline);
        }
    }
    private void refreshBookmarkStatus(
            java.util.List<SavedLocation> locations) {
        isBookmarked = false;
        savedLocationId = null;
        if (locations != null) {
            for (SavedLocation location : locations) {
                boolean sameCoordinates =
                        Math.abs(location.getGeoLat() - selectedLatitude) < 0.000001
                                && Math.abs(location.getGeoLng() - selectedLongitude) < 0.000001;
                if (sameCoordinates) {
                    isBookmarked = true;
                    savedLocationId = location.getId();
                    break;
                }
            }
        }
        updateBookmarkIcon();
    }
    private void checkMethodReachability() {
        Log.i(TAG, "method is reachable");
    }
    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        checkMethodReachability();
        weatherViewModel = new ViewModelProvider(this)
                .get(WeatherViewModel.class);
        savedLocationViewModel.getSavedLocations().observe(
                getViewLifecycleOwner(),
                locations -> refreshBookmarkStatus(locations)
        );
        savedLocationViewModel.getOperationSuccess().observe(
                getViewLifecycleOwner(),
                success -> {
                    if (Boolean.TRUE.equals(success)) {
                        String message = pendingSave
                                ? "City bookmarked!"
                                : "Bookmark removed.";
                        Toast.makeText(
                                requireContext(),
                                message,
                                Toast.LENGTH_SHORT
                        ).show();
                        pendingSave = false;
                    }
                }
        );
        savedLocationViewModel.getErrorMessage().observe(
                getViewLifecycleOwner(),
                error -> {
                    if (error != null && !error.isEmpty()) {
                        Toast.makeText(
                                requireContext(),
                                error,
                                Toast.LENGTH_SHORT
                        ).show();
                        pendingSave = false;
                    }
                }
        );
        savedLocationViewModel.loadSavedLocations();
        weatherViewModel.getLoading().observe(
                getViewLifecycleOwner(),
                isLoading -> {
                    if (isLoading != null && isLoading) {
                        binding.loadingIndicator.setVisibility(View.VISIBLE);
                        binding.weatherContent.setVisibility(View.GONE);
                        binding.errorMessage.setVisibility(View.GONE);
                    } else {
                        binding.loadingIndicator.setVisibility(View.GONE);
                    }
                });
        weatherViewModel.getWeather().observe(
                getViewLifecycleOwner(),
                weather -> {
                    if (weather != null) {
                        displayWeather(weather);
                    }
                });
        weatherViewModel.getError().observe(
                getViewLifecycleOwner(),
                error -> {
                    if (error != null && !error.isEmpty()) {
                        binding.weatherContent.setVisibility(View.GONE);
                        binding.errorMessage.setText(error);
                        binding.errorMessage.setVisibility(View.VISIBLE);
                    }
                });
        Bundle args = getArguments();
        if (args != null) {
            String city = args.getString("city", "");
            if (!city.isEmpty()) {
                if (args.containsKey("latitude")
                        && args.containsKey("longitude")) {
                    String coordinates =
                            selectedLatitude + "," + selectedLongitude;
                    weatherViewModel.loadWeather(coordinates);
                } else {
                    weatherViewModel.loadWeather(city);
                }
            }
        }
    }
    private void displayWeather(Weather weather) {
        selectedCity = weather.getCityName();
        selectedCountry = weather.getCountry();
        binding.detailCityName.setText(selectedCity);
        String region = weather.getRegion();
        String country = weather.getCountry();
        String location = region;
        if (location == null || location.isEmpty()) {
            location = country;
        } else if (country != null && !country.isEmpty()) {
            location = location + ", " + country;
        }
        binding.detailCityRegion.setText(location);
        // Read the saved temperature preference
        SharedPreferences preferences =
                requireContext().getSharedPreferences(
                        "WeatherNowSettings",
                        Context.MODE_PRIVATE
                );
        boolean isFahrenheit = preferences.getBoolean(
                "fahrenheit",
                false
        );
        // Display the selected temperature unit
        if (isFahrenheit) {
            binding.detailTemperatureF.setVisibility(View.VISIBLE);
            binding.detailTemperatureC.setVisibility(View.GONE);
            binding.detailTemperatureF.setText(
                    weather.getTemperatureF()
            );
        } else {
            binding.detailTemperatureC.setVisibility(View.VISIBLE);
            binding.detailTemperatureF.setVisibility(View.GONE);
            binding.detailTemperatureC.setText(
                    weather.getTemperatureC()
            );
        }
        binding.detailCondition.setText(weather.getCondition());
// Display Feels Like using the selected temperature unit
        if (isFahrenheit) {
            try {
                String feelsLikeC = weather.getFeelsLike()
                        .replace("°C", "")
                        .replace("°", "")
                        .trim();
                double temperatureC = Double.parseDouble(feelsLikeC);
                double temperatureF = (temperatureC * 9.0 / 5.0) + 32.0;
                binding.detailFeelsLike.setText(
                        String.format(java.util.Locale.getDefault(), "%.1f°F", temperatureF)
                );
            } catch (NumberFormatException e) {
                binding.detailFeelsLike.setText(weather.getFeelsLike());
            }
        } else {
            binding.detailFeelsLike.setText(weather.getFeelsLike());
        }
        binding.detailHumidity.setText(weather.getHumidity());
        binding.detailWind.setText(weather.getWindSpeed());
        binding.weatherContent.setVisibility(View.VISIBLE);
        binding.errorMessage.setVisibility(View.GONE);
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ((MainActivity) requireActivity()).setDetailMode(false);
        binding = null;
    }
}