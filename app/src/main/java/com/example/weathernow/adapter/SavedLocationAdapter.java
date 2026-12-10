package com.example.weathernow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.weathernow.R;
import com.example.weathernow.model.SavedLocation;
import java.util.ArrayList;
import java.util.List;

public class SavedLocationAdapter
        extends RecyclerView.Adapter<SavedLocationAdapter.SavedLocationViewHolder> {
    public interface OnSavedLocationClickListener {
        void onLocationClick(SavedLocation location);
        void onRemoveClick(SavedLocation location);
    }
    private final List<SavedLocation> savedLocations = new ArrayList<>();
    private final OnSavedLocationClickListener listener;
    public SavedLocationAdapter(OnSavedLocationClickListener listener) {
        this.listener = listener;
    }
    public void setSavedLocations(List<SavedLocation> locations) {
        savedLocations.clear();
        if (locations != null) {
            savedLocations.addAll(locations);
        }
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public SavedLocationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_saved_location, parent, false);
        return new SavedLocationViewHolder(view);
    }
    @Override
    public void onBindViewHolder(
            @NonNull SavedLocationViewHolder holder, int position) {
        SavedLocation location = savedLocations.get(position);
        holder.cityName.setText(location.getCityName());
        holder.countryName.setText(location.getCountry());
        holder.itemView.setOnClickListener(v ->
                listener.onLocationClick(location));
        holder.removeButton.setOnClickListener(v ->
                listener.onRemoveClick(location));
    }
    @Override
    public int getItemCount() {
        return savedLocations.size();
    }
    static class SavedLocationViewHolder extends RecyclerView.ViewHolder {
        TextView cityName;
        TextView countryName;
        ImageButton removeButton;
        public SavedLocationViewHolder(@NonNull View itemView) {
            super(itemView);
            cityName = itemView.findViewById(R.id.savedCityName);
            countryName = itemView.findViewById(R.id.savedCountryName);
            removeButton = itemView.findViewById(
                    R.id.removeSavedLocationButton);
        }
    }
}
