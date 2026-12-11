package com.example.cpsc411.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cpsc411.model.Cafe
import com.example.cpsc411.model.CafeRepository
import com.example.cpsc411.model.FavoriteCafe
import com.example.cpsc411.model.FavoritesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

sealed interface CafeUiState {
    data object Loading : CafeUiState
    data class Success(val cafes: List<Cafe>) : CafeUiState
    data class Error(val message: String) : CafeUiState
}

class CafeViewModel(
    private val repository: CafeRepository = CafeRepository()
) : ViewModel() {
    private val favoritesRepo = FavoritesRepository()

    var favorites by mutableStateOf<List<FavoriteCafe>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            favoritesRepo.observeFavorites().collect { favorites = it }
        }
    }

    fun toggleFavorite(cafe: Cafe) {
        viewModelScope.launch {
            try {
                if (favorites.any { it.id == cafe.id }) favoritesRepo.remove(cafe.id)
                else favoritesRepo.add(cafe)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Favorites", "Toggle failed", e)
            }
        }
    }

    fun removeFavorite(id: String) {
        viewModelScope.launch {
            try { favoritesRepo.remove(id) } catch (e: Exception) { Log.e("Favorites", "Remove failed", e) }
        }
    }
    var locationLabel by mutableStateOf("Fullerton, CA")
        private set
    private var loadJob: Job? = null

    var searchQuery by mutableStateOf("")
        private set
    private var lat = 33.8704
    private var lon = -117.9242
    private val radiusMiles = 0.5
    var uiState by mutableStateOf<CafeUiState>(CafeUiState.Loading)
        private set

    init {
        loadCafes()
    }

    fun useLocation(newLat: Double, newLon: Double, label: String) {
        lat = newLat
        lon = newLon
        locationLabel = label
        loadCafes()
    }

    fun onSearchChange(text: String) {
        searchQuery = text
    }

    fun submitSearch() = loadCafes()

    fun clearSearch() {
        searchQuery = ""
        loadCafes()
    }

    fun loadCafes() {
        viewModelScope.launch {
            loadJob?.cancel()
            loadJob = viewModelScope.launch {
                uiState = CafeUiState.Loading
                uiState = try {
                    CafeUiState.Success(repository.getNearbyCafes(lat, lon, radiusMiles, searchQuery)
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    CafeUiState.Error("Couldn't load cafes")
                }
            }
        }
    }
}