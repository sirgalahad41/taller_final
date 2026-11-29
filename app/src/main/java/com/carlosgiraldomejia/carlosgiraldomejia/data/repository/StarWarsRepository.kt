
package com.tunombre.holocron.data.repository

import android.util.Log
import com.tunombre.holocron.data.mapper.toDetalle
import com.tunombre.holocron.data.mapper.toPelicula
import com.tunombre.holocron.data.mapper.toPersonaje
import com.tunombre.holocron.data.model.DetallePersonaje
import com.tunombre.holocron.data.model.Pelicula
import com.tunombre.holocron.data.model.Personaje
import com.tunombre.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

data class PaginaPersonajes(
    val personajes: List<Personaje>,
    val hayMas: Boolean
)

class StarWarsRepository(private val api: StarWarsApiService) {

    private suspend fun <T> safeCall(
        block: suspend () -> T
    ): Result<T> =
        try {
            Result.success(block())
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (error: Exception) {
            Result.failure(error)
        }

    suspend fun obtenerPersonajes(
        pagina: Int
    ): Result<PaginaPersonajes> = safeCall {
        val response = api.obtenerPersonajes(pagina)

        PaginaPersonajes(
            personajes = response.results.map { it.toPersonaje() },
            hayMas = response.next != null
        )
    }

    suspend fun buscarPersonajes(
        texto: String
    ): Result<List<Personaje>> = safeCall {
        api.buscarPersonajes(texto).results.map { it.toPersonaje() }
    }

    suspend fun obtenerDetalle(
        id: Int
    ): Result<DetallePersonaje> = safeCall {
        val inicio = System.nanoTime()

        val personaje = api.obtenerPersonaje(id)

        val detalle = coroutineScope {
            val planeta = async {
                api.obtenerPlaneta(personaje.homeworld).name
            }

            val peliculas = personaje.films.map { url ->
                async {
                    api.obtenerPelicula(url).title
                }
            }.awaitAll()

            personaje.toDetalle(
                planeta = planeta.await(),
                peliculas = peliculas
            )
        }

        val tiempo = (System.nanoTime() - inicio) / 1_000_000

        Log.d("Holocron", "Detalle $id en $tiempo ms")

        detalle
    }

    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        api.obtenerPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }

    // Medición de la evidencia E6
    suspend fun medirE6(id: Int) {
        val tiemposSecuenciales = mutableListOf<Long>()
        val tiemposParalelos = mutableListOf<Long>()

        Log.d("E6", "===== INICIO DE MEDICIÓN E6 =====")
        Log.d("E6", "Personaje ID: $id")

        // Tres ejecuciones secuenciales
        repeat(3) { numero ->
            val inicio = System.nanoTime()

            val personaje = api.obtenerPersonaje(id)

            // Consultar primero el planeta
            api.obtenerPlaneta(personaje.homeworld)

            // Consultar las películas una por una
            personaje.films.forEach { url ->
                api.obtenerPelicula(url)
            }

            val tiempo = (System.nanoTime() - inicio) / 1_000_000

            tiemposSecuenciales.add(tiempo)

            Log.d("E6", "Secuencial ${numero + 1}: $tiempo ms")
        }

        // Tres ejecuciones paralelas
        repeat(3) { numero ->
            val inicio = System.nanoTime()

            val personaje = api.obtenerPersonaje(id)

            coroutineScope {
                val planeta = async {
                    api.obtenerPlaneta(personaje.homeworld)
                }

                val peliculas = personaje.films.map { url ->
                    async {
                        api.obtenerPelicula(url)
                    }
                }

                planeta.await()
                peliculas.awaitAll()
            }

            val tiempo = (System.nanoTime() - inicio) / 1_000_000

            tiemposParalelos.add(tiempo)

            Log.d("E6", "Paralelo ${numero + 1}: $tiempo ms")
        }

        val promedioSecuencial = tiemposSecuenciales.average()
        val promedioParalelo = tiemposParalelos.average()

        Log.d("E6", "===== RESULTADOS E6 =====")
        Log.d("E6", "Secuencial: $tiemposSecuenciales")
        Log.d("E6", "Paralelo: $tiemposParalelos")
        Log.d("E6", "Promedio secuencial: $promedioSecuencial ms")
        Log.d("E6", "Promedio paralelo: $promedioParalelo ms")
        Log.d("E6", "===== FIN DE MEDICIÓN E6 =====")
    }
}
