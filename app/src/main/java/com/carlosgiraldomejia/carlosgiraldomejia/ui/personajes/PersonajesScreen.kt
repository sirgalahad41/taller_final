package com.tunombre.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tunombre.holocron.ui.components.EmptyView
import com.tunombre.holocron.ui.components.ErrorView
import com.tunombre.holocron.ui.components.LoadingView

@Composable
fun PersonajesScreen(
    onVolver: () -> Unit,
    onDetalle: (Int) -> Unit,
    vm: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var consulta by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onVolver) { Text("Volver") }
        Text("Personajes", modifier = Modifier.padding(vertical = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = consulta,
                onValueChange = { consulta = it },
                modifier = Modifier.weight(1f),
                label = { Text("Buscar por nombre") },
                singleLine = true
            )
            Button(onClick = { vm.buscar(consulta) }, modifier = Modifier.padding(top = 8.dp)) {
                Text("Buscar")
            }
        }
        when (val actual = state) {
            PersonajesUiState.Loading -> LoadingView()
            is PersonajesUiState.Error -> ErrorView(actual.mensaje, vm::reintentar)
            is PersonajesUiState.Empty -> EmptyView("Ningún registro del Holocrón coincide con «${actual.consulta}».")
            is PersonajesUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(actual.personajes, key = { it.id }) { personaje ->
                        Card(Modifier.fillMaxWidth().clickable { onDetalle(personaje.id) }) {
                            Column(Modifier.padding(14.dp)) {
                                Text(personaje.nombre)
                                Text("Género: ${personaje.genero}")
                            }
                        }
                    }
                    item {
                        if (actual.errorPaginacion != null) {
                            Text(actual.errorPaginacion)
                            Button(onClick = vm::cargarMas) { Text("Reintentar carga") }
                        } else if (actual.cargandoMas) {
                            LoadingView()
                        } else if (actual.hayMas) {
                            Button(onClick = vm::cargarMas, modifier = Modifier.fillMaxWidth()) {
                                Text("Cargar más")
                            }
                        }
                    }
                }
            }
        }
    }
}
