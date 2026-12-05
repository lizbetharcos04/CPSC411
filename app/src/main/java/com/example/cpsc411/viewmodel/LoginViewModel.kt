
package com.example.cpsc411.viewmodel

import com.example.cpsc411.model.ApiClient
import com.example.cpsc411.model.LoginRequest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import com.example.cpsc411.model.TokenStorage

sealed interface LoginState {
    data object Idle : LoginState
    data object Loading : LoginState
    data object Success : LoginState
    data class Error(val message: String) : LoginState
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStorage = TokenStorage(application)
    var state by mutableStateOf<LoginState>(LoginState.Idle)
        private set

    fun login(username: String, password: String) {
        viewModelScope.launch {
            state = LoginState.Loading
            state = try {
                val response = ApiClient.authApi.login(LoginRequest(username, password))
                tokenStorage.saveToken(response.accessToken)
                LoginState.Success
            } catch (e: Exception) {
                Log.e("Login", "Login failed: ${e::class.java.simpleName} - ${e.message}", e)
                LoginState.Error("Invalid username or password")
            }
        }
    }
}