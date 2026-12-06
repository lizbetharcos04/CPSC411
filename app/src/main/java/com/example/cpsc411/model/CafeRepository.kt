package com.example.cpsc411.model

import android.location.Location
import com.example.cpsc411.BuildConfig
import kotlin.math.roundToInt

private const val METERS_PER_MILE = 1609.34

class CafeRepository {

    suspend fun getNearbyCafes(
        lat: Double,
        lon: Double,
        radiusMiles: Double
    ): List<Cafe> {
        val response = ApiClient.foursquareApi.search(
            auth = "Bearer ${BuildConfig.FSQ_API_KEY}",
            version = "2025-06-17",
            query = "coffee",
            latLng = "$lat,$lon",
            radiusMeters = (radiusMiles * METERS_PER_MILE).toInt(),
            sort = "DISTANCE",
            limit = 20
        )

        return (response.results ?: emptyList()).mapNotNull { place ->
            val id = place.id ?: return@mapNotNull null
            val name = place.name ?: return@mapNotNull null
            val pLat = place.latitude ?: return@mapNotNull null
            val pLon = place.longitude ?: return@mapNotNull null

            val results = FloatArray(1)
            Location.distanceBetween(lat, lon, pLat, pLon, results)
            val miles = (results[0] / METERS_PER_MILE * 10).roundToInt() / 10.0

            Cafe(id, name, place.location?.formattedAddress, miles, pLat, pLon)
        }
    }
}