package com.tunombre.holocron.data.mapper

import com.tunombre.holocron.data.model.DetallePersonaje
import com.tunombre.holocron.data.model.Pelicula
import com.tunombre.holocron.data.model.Personaje
import com.tunombre.holocron.data.remote.dto.PersonajeDto
import com.tunombre.holocron.data.remote.dto.PeliculaDto

fun String.idDesdeUrl(): Int =
    trimEnd('/').substringAfterLast('/').toInt()

private fun String.limpio(): String? =
    trim().takeIf { it.isNotEmpty() && !it.equals("unknown", true) && !it.equals("n/a", true) }

private fun String.aNumeroDouble(): Double? =
    limpio()?.replace(",", "")?.toDoubleOrNull()

fun PersonajeDto.toPersonaje() = Personaje(
    id = url.idDesdeUrl(),
    nombre = name,
    genero = gender.limpio() ?: "Desconocido"
)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>) = DetallePersonaje(
    id = url.idDesdeUrl(),
    nombre = name,
    alturaCm = height.aNumeroDouble()?.toInt(),
    pesoKg = mass.aNumeroDouble(),
    anioNacimiento = birthYear.limpio(),
    genero = gender.limpio() ?: "Desconocido",
    planetaNatal = planeta,
    peliculas = peliculas
)

fun PeliculaDto.toPelicula() = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)
