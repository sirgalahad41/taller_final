package com.tunombre.holocron.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(onPersonajes: () -> Unit, onPeliculas: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("HOLÓCRON GALÁCTICO", style = MaterialTheme.typography.headlineMedium)
        Text("Explora los archivos de la galaxia", modifier = Modifier.padding(vertical = 16.dp))
        Button(onClick = onPersonajes) { Text("Personajes") }
        Button(onClick = onPeliculas, modifier = Modifier.padding(top = 12.dp)) { Text("Películas") }
    }
}
