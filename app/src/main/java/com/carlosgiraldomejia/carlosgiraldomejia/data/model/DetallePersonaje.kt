package com.tunombre.holocron.data.model

data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val alturaCm: Int?,
    val pesoKg: Double?,
    val anioNacimiento: String?,
    val genero: String,
    val planetaNatal: String,
    val peliculas: List<String>
)
