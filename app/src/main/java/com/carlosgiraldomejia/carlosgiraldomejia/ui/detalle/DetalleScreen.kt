
package com.tunombre.holocron.ui.detalle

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tunombre.holocron.ui.components.ErrorView
import com.tunombre.holocron.ui.components.LoadingView

@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    vm: DetalleViewModel = viewModel(
        factory = DetalleViewModel.Factory
    )
) {
    val state = vm.uiState.collectAsStateWithLifecycle().value

    LaunchedEffect(id) {
        vm.cargar(id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Button(onClick = onVolver) {
            Text("Volver")
        }

        
        when (val actual = state) {

            DetalleUiState.Loading -> LoadingView()

            is DetalleUiState.Error -> {
                ErrorView(
                    actual.mensaje,
                    vm::reintentar
                )
            }

            is DetalleUiState.Success -> {
                val d = actual.detalle

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(d.nombre)

                        Text(
                            "Altura: ${d.alturaCm?.let { "$it cm" } ?: "Desconocido"}"
                        )

                        Text(
                            "Peso: ${d.pesoKg?.let { "$it kg" } ?: "Desconocido"}"
                        )

                        Text(
                            "Nacimiento: ${d.anioNacimiento ?: "Desconocido"}"
                        )

                        Text("Género: ${d.genero}")
                        Text("Planeta natal: ${d.planetaNatal}")
                        Text("Películas:")
                    }

                    items(d.peliculas) { titulo ->
                        Card {
                            Text(
                                titulo,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
