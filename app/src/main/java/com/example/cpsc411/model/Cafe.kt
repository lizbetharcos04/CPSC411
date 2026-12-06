package com.example.cpsc411.model

data class Cafe(
    val id: String,
    val name: String,
    val address: String?,
    val distanceMiles: Double,
    val lat: Double,
    val lon: Double
)