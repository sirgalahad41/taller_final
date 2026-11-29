package com.tunombre.holocron.ui.personajes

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

class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""
    private var ultimaOperacionFueBusqueda = false
    private var solicitudEnCurso = false

    init { cargarPrimeraPagina() }

    private fun cargarPrimeraPagina() {
        if (solicitudEnCurso) return
        solicitudEnCurso = true
        ultimaOperacionFueBusqueda = false
        ultimaConsulta = ""
        viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            paginaActual = 1
            repository.obtenerPersonajes(1).fold(
                onSuccess = { _uiState.value = PersonajesUiState.Success(it.personajes, it.hayMas) },
                onFailure = { _uiState.value = PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
            solicitudEnCurso = false
        }
    }

    fun cargarMas() {
        val actual = _uiState.value as? PersonajesUiState.Success ?: return
        if (!actual.hayMas || actual.cargandoMas || solicitudEnCurso) return
        solicitudEnCurso = true
        _uiState.value = actual.copy(cargandoMas = true, errorPaginacion = null)
        viewModelScope.launch {
            val siguiente = paginaActual + 1
            repository.obtenerPersonajes(siguiente).fold(
                onSuccess = { pagina ->
                    val ids = actual.personajes.map { it.id }.toHashSet()
                    val nuevos = pagina.personajes.filterNot { it.id in ids }
                    paginaActual = siguiente
                    _uiState.value = actual.copy(
                        personajes = actual.personajes + nuevos,
                        hayMas = pagina.hayMas,
                        cargandoMas = false
                    )
                },
                onFailure = {
                    _uiState.value = actual.copy(
                        cargandoMas = false,
                        errorPaginacion = it.aMensajeUsuario()
                    )
                }
            )
            solicitudEnCurso = false
        }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()
        if (consulta.isBlank()) {
            cargarPrimeraPagina()
            return
        }
        if (solicitudEnCurso) return
        solicitudEnCurso = true
        ultimaConsulta = consulta
        ultimaOperacionFueBusqueda = true
        viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            repository.buscarPersonajes(consulta).fold(
                onSuccess = { lista ->
                    _uiState.value = if (lista.isEmpty()) PersonajesUiState.Empty(consulta)
                    else PersonajesUiState.Success(lista, hayMas = false)
                },
                onFailure = { _uiState.value = PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
            solicitudEnCurso = false
        }
    }

    fun reintentar() {
        if (ultimaOperacionFueBusqueda && ultimaConsulta.isNotBlank()) buscar(ultimaConsulta)
        else cargarPrimeraPagina()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
