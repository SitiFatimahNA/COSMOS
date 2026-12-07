package com.siti.cosmos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.siti.cosmos.data.model.SolarBody
import com.siti.cosmos.data.repository.ApiResult
import com.siti.cosmos.data.repository.SolarSystemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class PlanetUiState(
    val isLoading: Boolean  = false,
    val body: SolarBody?    = null,
    val error: String?      = null,
    val planetName: String  = ""
)

class PlanetViewModel : ViewModel() {
    private val repository = SolarSystemRepository()

    private val _state = MutableStateFlow(PlanetUiState())
    val state: StateFlow<PlanetUiState> = _state

    fun load(nameEn: String) {
        // Skip if already loaded for same planet
        if (_state.value.planetName == nameEn && _state.value.body != null) return

        viewModelScope.launch {
            _state.value = PlanetUiState(isLoading = true, planetName = nameEn)
            when (val result = repository.getPlanetData(nameEn)) {
                is ApiResult.Success -> _state.value = PlanetUiState(
                    body       = result.data,
                    planetName = nameEn
                )
                is ApiResult.Error -> _state.value = PlanetUiState(
                    error      = result.message,
                    planetName = nameEn
                )
                is ApiResult.Loading -> Unit
            }
        }
    }

    fun retry(nameEn: String) {
        _state.value = PlanetUiState()
        load(nameEn)
    }
}
