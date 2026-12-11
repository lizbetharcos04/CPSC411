package com.example.cpsc411.viewmodel

import android.util.Log
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cpsc411.model.AuthRepository
import com.example.cpsc411.model.authMessage
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class CreateAccountViewModel : ViewModel() {
    private val repo = AuthRepository()

    var state by mutableStateOf<LoginState>(LoginState.Idle)
        private set

    fun createAccount(email: String, password: String, confirm: String) {
        val e = email.trim()
        val problem = when {
            !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> "Enter a valid email address"
            password.length < 6 -> "Password must be at least 6 characters"
            password != confirm -> "Passwords don't match"
            else -> null
        }
        if (problem != null) {
            state = LoginState.Error(problem)
            return
        }
        viewModelScope.launch {
            state = LoginState.Loading
            state = try {
                repo.signUp(e, password)
                LoginState.Success
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: Exception) {
                LoginState.Error(authMessage(ex))
            }
        }
    }
}