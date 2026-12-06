package com.example.cpsc411.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cpsc411.model.Cafe
import com.example.cpsc411.model.CafeRepository
import kotlinx.coroutines.launch

sealed interface CafeUiState {
    data object Loading : CafeUiState
    data class Success(val cafes: List<Cafe>) : CafeUiState
    data class Error(val message: String) : CafeUiState
}

class CafeViewModel(
    private val repository: CafeRepository = CafeRepository()
) : ViewModel() {

    var uiState by mutableStateOf<CafeUiState>(CafeUiState.Loading)
        private set

    init { loadCafes() }

    fun loadCafes() {
        viewModelScope.launch {
            uiState = CafeUiState.Loading
            uiState = try {
                val t0 = System.currentTimeMillis()
                val cafes = repository.getNearbyCafes(
                    lat = 33.8704,
                    lon = -117.9242,
                    radiusMiles = 0.5
                )
                Log.d("Timing", "Overpass: ${System.currentTimeMillis() - t0} ms")
                CafeUiState.Success(
                    repository.getNearbyCafes(lat = 33.8704, lon = -117.9242, radiusMiles = 0.5)
                )
            } catch (e: Exception) {
                Log.e("Cafes", "Load failed", e)
                CafeUiState.Error("Couldn't load cafes")
            }

        }

    }
}