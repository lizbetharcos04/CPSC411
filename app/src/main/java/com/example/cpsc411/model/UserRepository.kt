package com.example.cpsc411.model

import kotlinx.coroutines.delay

class UserRepository {

    suspend fun fetchUserData() : UserData {
        delay(2000)
        return UserData(
            id = 1,
            name = "Test User",
            email = "test@test.com"
        )
    }
}