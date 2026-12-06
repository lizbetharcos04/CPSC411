package com.example.cpsc411.model

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

data class FsqResponse(val results: List<FsqPlace>? = null)

data class FsqPlace(
    @SerializedName("fsq_place_id") val id: String? = null,
    val name: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val location: FsqLocation? = null
)

data class FsqLocation(
    @SerializedName("formatted_address") val formattedAddress: String? = null
)

interface FoursquareApi {
    @GET("places/search")
    suspend fun search(
        @Header("Authorization") auth: String,
        @Header("X-Places-Api-Version") version: String,
        @Query("query") query: String,
        @Query("ll") latLng: String,
        @Query("radius") radiusMeters: Int,
        @Query("sort") sort: String,
        @Query("limit") limit: Int
    ): FsqResponse
}