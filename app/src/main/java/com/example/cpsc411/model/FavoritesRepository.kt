package com.example.cpsc411.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

data class FavoriteCafe(
    val id: String,
    val name: String,
    val address: String?,
    val lat: Double,
    val lon: Double
)

class FavoritesRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun favorites(uid: String) =
        db.collection("users").document(uid).collection("favorites")

    private fun uidFlow(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeFavorites(): Flow<List<FavoriteCafe>> =
        uidFlow().flatMapLatest { uid ->
            if (uid == null) {
                flowOf(emptyList())
            } else {
                callbackFlow {
                    val registration = favorites(uid).addSnapshotListener { snap, error ->
                        if (error != null) {
                            trySend(emptyList())
                        } else {
                            trySend(snap?.documents?.mapNotNull { it.toFavorite() } ?: emptyList())
                        }
                    }
                    awaitClose { registration.remove() }
                }
            }
        }

    suspend fun add(cafe: Cafe) {
        val uid = auth.currentUser?.uid ?: return
        val data = mapOf<String, Any?>(
            "name" to cafe.name,
            "address" to cafe.address,
            "lat" to cafe.lat,
            "lon" to cafe.lon,
            "savedAt" to FieldValue.serverTimestamp()
        )
        favorites(uid).document(cafe.id).set(data).await()
    }

    suspend fun remove(cafeId: String) {
        val uid = auth.currentUser?.uid ?: return
        favorites(uid).document(cafeId).delete().await()
    }

    private fun DocumentSnapshot.toFavorite(): FavoriteCafe? {
        val name = getString("name") ?: return null
        return FavoriteCafe(
            id = id,
            name = name,
            address = getString("address"),
            lat = getDouble("lat") ?: 0.0,
            lon = getDouble("lon") ?: 0.0
        )
    }
}