package com.tunombre.holocron.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.io.IOException
import retrofit2.HttpException

@Composable
fun LoadingView() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) { CircularProgressIndicator() }
}

@Composable
fun ErrorView(mensaje: String, onReintentar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(mensaje, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}

@Composable
fun EmptyView(mensaje: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) { Text(mensaje) }
}

fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException -> if (code() == 404) {
        "No encontramos ese registro en el Holocrón."
    } else {
        "El servidor tuvo un problema (${code()})."
    }
    else -> "Ocurrió un error inesperado."
}

@Preview
@Composable
private fun LoadingPreview() { LoadingView() }

@Preview
@Composable
private fun EmptyPreview() { EmptyView("No hay resultados") }

@Preview
@Composable
private fun ErrorPreview() { ErrorView("Error de conexión") {} }
