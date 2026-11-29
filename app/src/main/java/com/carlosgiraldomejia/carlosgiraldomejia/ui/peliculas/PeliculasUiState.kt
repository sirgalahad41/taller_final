package com.tunombre.holocron.ui.peliculas

import com.tunombre.holocron.data.model.Pelicula

sealed interface PeliculasUiState {
    data object Loading : PeliculasUiState
    data class Success(val peliculas: List<Pelicula>) : PeliculasUiState
    data class Error(val mensaje: String) : PeliculasUiState
}
