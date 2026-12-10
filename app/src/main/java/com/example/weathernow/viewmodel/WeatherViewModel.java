package com.example.weathernow.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.weathernow.model.City;
import com.example.weathernow.model.Weather;
import com.example.weathernow.repository.WeatherRepository;
import java.util.ArrayList;
import okhttp3.Call;

public class WeatherViewModel extends ViewModel {
    private final WeatherRepository repository;
    private final MutableLiveData<Weather> weather =
            new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading =
            new MutableLiveData<>(false);
    private final MutableLiveData<String> error =
            new MutableLiveData<>();
    private final MutableLiveData<ArrayList<City>> searchResults =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> searchLoading =
            new MutableLiveData<>(false);
    private final MutableLiveData<String> searchError =
            new MutableLiveData<>();
    private Call currentCall;
    private Call currentSearchCall;
    public WeatherViewModel() {
        repository = new WeatherRepository();
    }
    public LiveData<Weather> getWeather() {
        return weather;
    }
    public LiveData<Boolean> getLoading() {
        return loading;
    }
    public LiveData<String> getError() {
        return error;
    }
    public LiveData<ArrayList<City>> getSearchResults() {
        return searchResults;
    }
    public LiveData<Boolean> getSearchLoading() {
        return searchLoading;
    }
    public LiveData<String> getSearchError() {
        return searchError;
    }
    public void loadWeather(String city) {
        if (currentCall != null) {
            currentCall.cancel();
        }
        loading.setValue(true);
        error.setValue(null);
        currentCall = repository.getWeather(
                city,
                new WeatherRepository.WeatherCallback() {
                    @Override
                    public void onSuccess(Weather result) {
                        weather.setValue(result);
                        loading.setValue(false);
                        currentCall = null;
                    }
                    @Override
                    public void onError(String message) {
                        error.setValue(message);
                        loading.setValue(false);
                        currentCall = null;
                    }
                }
        );
    }
    public void searchCities(String query) {
        if (currentSearchCall != null) {
            currentSearchCall.cancel();
        }
        searchError.setValue(null);
        searchLoading.setValue(true);
        currentSearchCall = repository.searchCities(
                query,
                new WeatherRepository.CitySearchCallback() {
                    @Override
                    public void onSuccess(ArrayList<City> cities) {
                        searchResults.setValue(cities);
                        searchLoading.setValue(false);
                        currentSearchCall = null;
                    }
                    @Override
                    public void onError(String message) {
                        searchError.setValue(message);
                        searchLoading.setValue(false);
                        currentSearchCall = null;
                    }
                }
        );
    }
    @Override
    protected void onCleared() {
        super.onCleared();
        if (currentCall != null) {
            currentCall.cancel();
            currentCall = null;
        }
        if (currentSearchCall != null) {
            currentSearchCall.cancel();
            currentSearchCall = null;
        }
    }
}
