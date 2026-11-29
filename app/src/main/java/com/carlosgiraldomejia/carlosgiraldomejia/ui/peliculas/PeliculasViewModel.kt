package com.tunombre.holocron.ui.peliculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tunombre.holocron.HolocronApp
import com.tunombre.holocron.data.repository.StarWarsRepository
import com.tunombre.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(private val repository: StarWarsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)
    val uiState: StateFlow<PeliculasUiState> = _uiState.asStateFlow()

    init { cargar() }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.value = PeliculasUiState.Loading
            repository.obtenerPeliculas().fold(
                onSuccess = { _uiState.value = PeliculasUiState.Success(it) },
                onFailure = { _uiState.value = PeliculasUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun reintentar() = cargar()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PeliculasViewModel(app.container.repository)
            }
        }
    }
}
