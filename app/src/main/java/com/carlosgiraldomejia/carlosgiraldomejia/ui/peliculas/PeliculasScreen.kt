package com.tunombre.holocron.ui.peliculas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tunombre.holocron.ui.components.ErrorView
import com.tunombre.holocron.ui.components.LoadingView

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    vm: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val state = vm.uiState.collectAsStateWithLifecycle().value
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onVolver) { Text("Volver") }
        Text("Películas", modifier = Modifier.padding(vertical = 10.dp))
        when (val actual = state) {
            PeliculasUiState.Loading -> LoadingView()
            is PeliculasUiState.Error -> ErrorView(actual.mensaje, vm::reintentar)
            is PeliculasUiState.Success -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(actual.peliculas, key = { it.id }) { pelicula ->
                    Card {
                        Column(Modifier.padding(14.dp)) {
                            Text("Episodio ${pelicula.episodio} — ${pelicula.titulo}")
                            Text("Director: ${pelicula.director}")
                            Text("Estreno: ${pelicula.fechaEstreno}")
                        }
                    }
                }
            }
        }
    }
}
