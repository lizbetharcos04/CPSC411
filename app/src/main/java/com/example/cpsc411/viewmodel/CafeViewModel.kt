package com.example.cpsc411.viewmodel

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
    var locationLabel by mutableStateOf("Fullerton, CA")
        private set

    private var lat = 33.8704
    private var lon = -117.9242
    private val radiusMiles = 0.5
    var uiState by mutableStateOf<CafeUiState>(CafeUiState.Loading)
        private set

    init { loadCafes() }

    fun useLocation(newLat: Double, newLon: Double, label: String) {
        lat = newLat
        lon = newLon
        locationLabel = label
        loadCafes()
    }
    fun loadCafes() {
        viewModelScope.launch {
            uiState = CafeUiState.Loading
            uiState = try {
                CafeUiState.Success(repository.getNearbyCafes(lat, lon, radiusMiles))
            } catch (e: Exception) {
                CafeUiState.Error("Couldn't load cafes")
            }
        }
    }
}