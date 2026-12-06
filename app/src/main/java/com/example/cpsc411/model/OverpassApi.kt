package com.example.cpsc411.model
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

data class OverpassResponse(val elements: List<OverpassElement>)

data class OverpassElement(
    val id: Long,
    val lat: Double? = null,
    val lon: Double? = null,
    val center: Center? = null,
    val tags: Map<String, String>? = null
)

data class Center(val lat: Double, val lon: Double)

interface OverpassApi {
    @GET("interpreter")
    suspend fun query(@Query("data") data: String): ResponseBody

}