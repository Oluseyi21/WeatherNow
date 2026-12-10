package com.example.weathernow.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.weathernow.R;
import com.example.weathernow.adapter.SavedLocationAdapter;
import com.example.weathernow.databinding.FragmentSavedBinding;
import com.example.weathernow.model.SavedLocation;
import com.example.weathernow.viewmodel.SavedLocationViewModel;
import java.util.List;

public class SavedFragment extends Fragment {
    private FragmentSavedBinding binding;
    private SavedLocationViewModel viewModel;
    private SavedLocationAdapter adapter;
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentSavedBinding.inflate(
                inflater, container, false);
        viewModel = new ViewModelProvider(this)
                .get(SavedLocationViewModel.class);
        adapter = new SavedLocationAdapter(
                new SavedLocationAdapter.OnSavedLocationClickListener() {
                    @Override
                    public void onLocationClick(SavedLocation location) {
                        WeatherDetailFragment detailFragment =
                                WeatherDetailFragment.newInstance(
                                        location.getCityName(),
                                        location.getCountry(),
                                        location.getGeoLat(),
                                        location.getGeoLng()
                                );
                        requireActivity().getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragment_container, detailFragment)
                                .addToBackStack(null)
                                .commit();
                    }
                    @Override
                    public void onRemoveClick(SavedLocation location) {
                        viewModel.deleteLocation(location.getId());
                    }
                });
        binding.savedCitiesRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext()));
        binding.savedCitiesRecyclerView.setAdapter(adapter);
        return binding.getRoot();
    }
    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel.getSavedLocations().observe(
                getViewLifecycleOwner(),
                locations -> {
                    adapter.setSavedLocations(locations);
                    updateEmptyState(locations);
                });
        viewModel.getErrorMessage().observe(
                getViewLifecycleOwner(),
                message -> {
                    if (message != null) {
                        Toast.makeText(
                                requireContext(),
                                message,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
        viewModel.getOperationSuccess().observe(
                getViewLifecycleOwner(),
                success -> {
                    if (Boolean.TRUE.equals(success)) {
                        Toast.makeText(
                                requireContext(),
                                "Saved location removed.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
        viewModel.loadSavedLocations();
    }
    private void updateEmptyState(List<SavedLocation> locations) {
        if (locations == null || locations.isEmpty()) {
            binding.emptySavedLayout.setVisibility(View.VISIBLE);
            binding.savedCitiesRecyclerView.setVisibility(View.GONE);
        } else {
            binding.emptySavedLayout.setVisibility(View.GONE);
            binding.savedCitiesRecyclerView.setVisibility(View.VISIBLE);
        }
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
