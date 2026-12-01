package com.example.cpsc411.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cpsc411.model.UserData
import com.example.cpsc411.model.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel(){
    val state: Any
        get() {
            TODO()
        }
    private val userRepository = UserRepository()
    private val _userData = MutableLiveData<UserData?>(null)

    val userData: LiveData<UserData?> = _userData

    fun getUserData() {
        viewModelScope.launch {
            val userResult = userRepository.fetchUserData()
            _userData.postValue(userResult)
        }
    }
}