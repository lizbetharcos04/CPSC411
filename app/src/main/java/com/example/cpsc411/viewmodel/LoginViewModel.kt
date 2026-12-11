
package com.example.cpsc411.viewmodel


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
import com.example.cpsc411.model.AuthRepository
import com.example.cpsc411.model.authMessage
import kotlin.coroutines.cancellation.CancellationException

sealed interface LoginState {
    data object Idle : LoginState
    data object Loading : LoginState
    data object Success : LoginState
    data class Error(val message: String) : LoginState
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AuthRepository()
    var state by mutableStateOf<LoginState>(LoginState.Idle)
        private set
    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            state = LoginState.Error("Enter your email and password")
            return
        }
        viewModelScope.launch {
            state = LoginState.Loading
            state = try {
                repo.signIn(username.trim(), password)
                LoginState.Success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                LoginState.Error(authMessage(e))
            }
        }
    }
}