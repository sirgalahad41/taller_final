package com.tunombre.holocron.ui.detalle

import com.tunombre.holocron.data.model.DetallePersonaje

sealed interface DetalleUiState {
    data object Loading : DetalleUiState
    data class Success(val detalle: DetallePersonaje) : DetalleUiState
    data class Error(val mensaje: String) : DetalleUiState
}
