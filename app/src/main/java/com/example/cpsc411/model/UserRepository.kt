package com.example.cpsc411.model

import com.google.firebase.auth.FirebaseAuth

class UserRepository(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {

    suspend fun fetchUserData(): UserData {
        val user = auth.currentUser ?: throw IllegalStateException("Not signed in")
        return UserData(
            id = 0,
            name = user.displayName ?: user.email?.substringBefore("@") ?: "Friend",
            email = user.email ?: ""
        )
    }
}