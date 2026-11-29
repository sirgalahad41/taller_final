
package com.tunombre.holocron.ui.detalle

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tunombre.holocron.HolocronApp
import com.tunombre.holocron.data.repository.StarWarsRepository
import com.tunombre.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetalleViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)

    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var idCargado: Int? = null
    private var cargaEnCurso = false
    private var medicionEnCurso = false

    fun cargar(id: Int) {
        if (idCargado == id || cargaEnCurso) return

        cargarInterno(id)
    }

    private fun cargarInterno(id: Int) {
        idCargado = id
        cargaEnCurso = true

        viewModelScope.launch {
            try {
                _uiState.value = DetalleUiState.Loading

                repository.obtenerDetalle(id).fold(
                    onSuccess = {
                        _uiState.value = DetalleUiState.Success(it)
                    },
                    onFailure = {
                        _uiState.value =
                            DetalleUiState.Error(it.aMensajeUsuario())
                    }
                )
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                _uiState.value =
                    DetalleUiState.Error(error.aMensajeUsuario())
            } finally {
                cargaEnCurso = false
            }
        }
    }

    fun reintentar() {
        val id = idCargado ?: return

        idCargado = null
        cargarInterno(id)
    }

    // Ejecuta las seis mediciones de la evidencia E6
    fun ejecutarMedicionE6() {
        if (medicionEnCurso) return

        viewModelScope.launch {
            medicionEnCurso = true

            try {
                Log.d("E6", "Iniciando mediciones...")

                repository.medirE6(1)

            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                Log.e("E6", "Error durante la medición", error)
            } finally {
                medicionEnCurso = false
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                            as HolocronApp

                DetalleViewModel(app.container.repository)
            }
        }
    }
}
