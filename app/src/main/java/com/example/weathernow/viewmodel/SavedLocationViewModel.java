package com.example.weathernow.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.weathernow.model.SavedLocation;
import com.example.weathernow.repository.SavedLocationRepository;
import com.google.firebase.firestore.ListenerRegistration;
import java.util.ArrayList;
import java.util.List;

public class SavedLocationViewModel extends ViewModel {
    private final SavedLocationRepository repository;
    private final MutableLiveData<List<SavedLocation>> savedLocations =
            new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>();
    private final MutableLiveData<Boolean> operationSuccess =
            new MutableLiveData<>();
    private ListenerRegistration savedLocationsListener;
    public SavedLocationViewModel() {
        repository = new SavedLocationRepository();
        savedLocations.setValue(new ArrayList<>());
        operationSuccess.setValue(false);
    }
    public LiveData<List<SavedLocation>> getSavedLocations() {
        return savedLocations;
    }
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    public LiveData<Boolean> getOperationSuccess() {
        return operationSuccess;
    }
    public void loadSavedLocations() {
        if (savedLocationsListener != null) {
            savedLocationsListener.remove();
        }
        savedLocationsListener =
                repository.listenToSavedLocations(
                        new SavedLocationRepository.SavedLocationsCallback() {
                            @Override
                            public void onSuccess(List<SavedLocation> locations) {
                                savedLocations.postValue(locations);
                            }
                            @Override
                            public void onError(String message) {
                                errorMessage.postValue(message);
                            }
                        });
    }
    public void saveLocation(SavedLocation location) {
        errorMessage.setValue(null);
        operationSuccess.setValue(false);
        repository.saveLocation(
                location,
                new SavedLocationRepository.OperationCallback() {
                    @Override
                    public void onSuccess() {
                        operationSuccess.postValue(true);
                    }
                    @Override
                    public void onError(String message) {
                        errorMessage.postValue(message);
                    }
                });
    }
    public void deleteLocation(String documentId) {
        errorMessage.setValue(null);
        operationSuccess.setValue(false);
        repository.deleteLocation(
                documentId,
                new SavedLocationRepository.OperationCallback() {
                    @Override
                    public void onSuccess() {
                        operationSuccess.postValue(true);
                    }
                    @Override
                    public void onError(String message) {
                        errorMessage.postValue(message);
                    }
                });
    }
    @Override
    protected void onCleared() {
        super.onCleared();
        if (savedLocationsListener != null) {
            savedLocationsListener.remove();
            savedLocationsListener = null;
        }
    }
}