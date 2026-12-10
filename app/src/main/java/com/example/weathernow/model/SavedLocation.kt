package com.example.weathernow.model

import com.google.firebase.firestore.DocumentId

data class SavedLocation(
    var cityName: String,
    var country: String,
    var geoLat: Double,
    var geoLng: Double
)
{
    @DocumentId
    var id: String? = null
    constructor() : this("", "", 0.0, 0.0)
}