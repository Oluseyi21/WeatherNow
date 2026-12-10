package com.example.weathernow.repository;

import com.example.weathernow.model.SavedLocation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SavedLocationRepository {
    private final FirebaseFirestore firestore;
    private final FirebaseAuth firebaseAuth;
    public SavedLocationRepository() {
        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
    }
    public interface OperationCallback {
        void onSuccess();
        void onError(String message);
    }
    public interface SavedLocationsCallback {
        void onSuccess(List<SavedLocation> locations);
        void onError(String message);
    }
    private CollectionReference getSavedLocationsCollection() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            return null;
        }
        return firestore.collection("users")
                .document(user.getUid())
                .collection("savedLocations");
    }
    public void saveLocation(SavedLocation location,
                             OperationCallback callback) {
        CollectionReference collection = getSavedLocationsCollection();
        if (collection == null) {
            callback.onError("Please log in to save locations.");
            return;
        }
        String key = location.getCityName().trim().toLowerCase()
                + "|" + location.getCountry().trim().toLowerCase()
                + "|" + location.getGeoLat()
                + "|" + location.getGeoLng();
        String documentId = UUID.nameUUIDFromBytes(
                key.getBytes(StandardCharsets.UTF_8)
        ).toString();
        collection.document(documentId)
                .set(location)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(error ->
                        callback.onError("Unable to save location.")
                );
    }
    public ListenerRegistration listenToSavedLocations(
            SavedLocationsCallback callback) {
        CollectionReference collection = getSavedLocationsCollection();
        if (collection == null) {
            callback.onError("Please log in to view saved locations.");
            return null;
        }
        return collection.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                callback.onError("Unable to load saved locations.");
                return;
            }
            List<SavedLocation> locations = new ArrayList<>();
            if (snapshot != null) {
                for (SavedLocation location : snapshot.toObjects(
                        SavedLocation.class)) {
                    locations.add(location);
                }
            }
            callback.onSuccess(locations);
        });
    }
    public void deleteLocation(String documentId,
                               OperationCallback callback) {
        CollectionReference collection = getSavedLocationsCollection();
        if (collection == null) {
            callback.onError("Please log in to remove locations.");
            return;
        }
        collection.document(documentId)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(error ->
                        callback.onError("Unable to remove location.")
                );
    }
}
