package com.example.cpsc411.model

import kotlinx.coroutines.delay

class CafeRepository {
    suspend fun getNearbyCafes(): List<Cafe> {
        delay(1000) // simulates a network call
        return listOf(
            Cafe(1, "Sunrise Coffee", "123 Main St", 0.2),
            Cafe(2, "Bean There", "45 Harbor Blvd", 0.4),
            Cafe(3, "The Daily Grind", "9 Chapman Ave", 0.8)
        )
    }
}