package com.example.cpsc411.model

import android.location.Location
import com.example.cpsc411.BuildConfig
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val METERS_PER_MILE = 1609.34
private const val USE_FAKE_DATA = false
class CafeRepository {


    private val fakeCafes = listOf(
        Cafe("1", "Sunrise Coffee", "123 Main St", 0.2, 33.87, -117.92),
        Cafe("2", "Bean There", "45 Harbor Blvd", 0.4, 33.88, -117.93),
        Cafe("3", "The Daily Grind", "9 Chapman Ave", 0.8, 33.86, -117.91),
        Cafe("4", "The Original Roasted Bean Coffee House and Bakery", null, 1.1, 33.85, -117.90)
    )

    suspend fun getNearbyCafes(

        lat: Double,
        lon: Double,
        radiusMiles: Double,
        query: String = "",
    ): List<Cafe> {
        val term = query.trim().ifEmpty { "coffee" }

        if (USE_FAKE_DATA) {
            delay(500)        // keeps the loading spinner visible
            return if (query.isBlank()) fakeCafes else fakeCafes.filter {
                it.name.contains(term, ignoreCase = true) ||
                        it.address?.contains(term, ignoreCase = true) == true
            }
        }
        val response = ApiClient.foursquareApi.search(
            auth = "Bearer ${BuildConfig.FSQ_API_KEY}",
            version = "2025-06-17",
            query = term,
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