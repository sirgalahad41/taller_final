package com.tunombre.holocron.data.remote

import com.tunombre.holocron.data.remote.dto.PageDto
import com.tunombre.holocron.data.remote.dto.PersonajeDto
import com.tunombre.holocron.data.remote.dto.PlanetaDto
import com.tunombre.holocron.data.remote.dto.PeliculaDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface StarWarsApiService {
    @GET("people/")
    suspend fun obtenerPersonajes(@Query("page") pagina: Int): PageDto<PersonajeDto>

    @GET("people/")
    suspend fun buscarPersonajes(@Query("search") consulta: String): PageDto<PersonajeDto>

    @GET("people/{id}/")
    suspend fun obtenerPersonaje(@Path("id") id: Int): PersonajeDto

    @GET
    suspend fun obtenerPlaneta(@Url url: String): PlanetaDto

    @GET
    suspend fun obtenerPelicula(@Url url: String): PeliculaDto

    @GET("films/")
    suspend fun obtenerPeliculas(): PageDto<PeliculaDto>
}
