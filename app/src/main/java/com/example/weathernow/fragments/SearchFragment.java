package com.example.weathernow.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.weathernow.R;
import com.example.weathernow.adapter.CityAdapter;
import com.example.weathernow.databinding.FragmentSearchBinding;
import com.example.weathernow.model.City;
import com.example.weathernow.viewmodel.WeatherViewModel;
import java.util.ArrayList;

public class SearchFragment extends Fragment {
    private static final String TAG = "SearchFragment";
    private FragmentSearchBinding binding;
    private ArrayList<City> cities;
    private CityAdapter adapter;
    private WeatherViewModel weatherViewModel;
    private Handler searchHandler;
    private Runnable searchRunnable;
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(
                inflater, container, false);
        initSearchDiagnostics();
        searchHandler = new Handler(Looper.getMainLooper());
        // Popular cities
        cities = new ArrayList<>();
        cities.add(new City(
                "Toronto",
                "Ontario",
                "Canada",
                43.6532,
                -79.3832
        ));
        cities.add(new City(
                "Montreal",
                "Quebec",
                "Canada",
                45.5019,
                -73.5674
        ));
        cities.add(new City(
                "London",
                "Greater London",
                "United Kingdom",
                51.5072,
                -0.1276
        ));
        cities.add(new City(
                "Tokyo",
                "Tokyo",
                "Japan",
                35.6762,
                139.6503
        ));
        cities.add(new City(
                "Sydney",
                "New South Wales",
                "Australia",
                -33.8688,
                151.2093
        ));
        cities.add(new City(
                "New York",
                "New York",
                "United States",
                40.7128,
                -74.0060
        ));
        // Set up RecyclerView
        adapter = new CityAdapter(
                new ArrayList<>(cities),
                city -> openWeatherDetail(city)
        );
        binding.cityRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext()));
        binding.cityRecyclerView.setAdapter(adapter);
        // Display popular cities immediately
        binding.searchSectionTitle.setText(
                getString(R.string.popular_cities));
        binding.noResultsText.setVisibility(View.GONE);
        binding.searchLoadingIndicator.setVisibility(View.GONE);
        return binding.getRoot();
    }
    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        weatherViewModel = new ViewModelProvider(this)
                .get(WeatherViewModel.class);
        observeSearchResults();
        setupSearchInput();
    }
    private void observeSearchResults() {
        // Observe API search results
        weatherViewModel.getSearchResults().observe(
                getViewLifecycleOwner(), results -> {
                    String currentQuery = binding.searchInput
                            .getText().toString().trim();
                    // Ignore initial empty results when no search is active
                    if (currentQuery.length() < 3) {
                        return;
                    }
                    if (results != null) {
                        adapter.updateList(new ArrayList<>(results));
                        if (results.isEmpty()) {
                            binding.noResultsText.setText(
                                    "No cities found.");
                            binding.noResultsText.setVisibility(
                                    View.VISIBLE);
                        } else {
                            binding.noResultsText.setVisibility(
                                    View.GONE);
                        }
                    }
                });
        // Observe search loading state
        weatherViewModel.getSearchLoading().observe(
                getViewLifecycleOwner(), isLoading -> {
                    if (isLoading != null) {
                        binding.searchLoadingIndicator.setVisibility(
                                isLoading ? View.VISIBLE : View.GONE);
                    }
                });
        // Observe search errors
        weatherViewModel.getSearchError().observe(
                getViewLifecycleOwner(), error -> {
                    String currentQuery = binding.searchInput
                            .getText().toString().trim();
                    if (currentQuery.length() >= 3
                            && error != null && !error.isEmpty()) {
                        adapter.updateList(new ArrayList<>());
                        binding.noResultsText.setText(error);
                        binding.noResultsText.setVisibility(
                                View.VISIBLE);
                    }
                });
    }
    private void setupSearchInput() {
        binding.searchInput.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }
                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {
                        handleSearch(s.toString());
                    }
                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                });
    }
    private void handleSearch(String searchText) {
        String query = searchText.trim();
        // Cancel any pending search
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
        if (query.isEmpty()) {
            // Show popular cities when search is empty
            binding.searchSectionTitle.setText(
                    getString(R.string.popular_cities));
            adapter.updateList(new ArrayList<>(cities));
            binding.noResultsText.setVisibility(View.GONE);
            binding.searchLoadingIndicator.setVisibility(View.GONE);
            return;
        }
        binding.searchSectionTitle.setText("Search Results");
        if (query.length() < 3) {
            // Require at least three characters
            adapter.updateList(new ArrayList<>());
            binding.searchLoadingIndicator.setVisibility(View.GONE);
            binding.noResultsText.setText(
                    "Enter at least 3 characters to search.");
            binding.noResultsText.setVisibility(View.VISIBLE);
            return;
        }
        // Clear previous results while waiting
        adapter.updateList(new ArrayList<>());
        binding.noResultsText.setVisibility(View.GONE);
        // Delay request briefly after typing
        searchRunnable = () -> {
            if (weatherViewModel != null) {
                weatherViewModel.searchCities(query);
            }
        };
        searchHandler.postDelayed(searchRunnable, 400);
    }
    private void openWeatherDetail(City city) {
        String location = city.getRegion();
        if (location == null || location.isEmpty()) {
            location = city.getCountry();
        } else if (city.getCountry() != null
                && !city.getCountry().isEmpty()) {
            location = location + ", " + city.getCountry();
        }
        WeatherDetailFragment detailFragment =
                WeatherDetailFragment.newInstance(
                        city.getName(),
                        location,
                        city.getLatitude(),
                        city.getLongitude()
                );
        FragmentTransaction transaction =
                getParentFragmentManager().beginTransaction();
        transaction.hide(this);
        transaction.add(
                R.id.fragment_container,
                detailFragment,
                "WEATHER_DETAIL"
        );
        transaction.addToBackStack("weather_detail");
        transaction.commit();
    }
    private void initSearchDiagnostics() {
        Log.i(TAG, "search diagnostics enabled");
    }
    @Override
    public void onDestroyView() {
        if (searchRunnable != null && searchHandler != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
        super.onDestroyView();
        binding = null;
    }
}
