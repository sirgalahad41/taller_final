package com.tunombre.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tunombre.holocron.ui.detalle.DetalleScreen
import com.tunombre.holocron.ui.home.HomeScreen
import com.tunombre.holocron.ui.peliculas.PeliculasScreen
import com.tunombre.holocron.ui.personajes.PersonajesScreen

@Composable
fun HolocronNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onPersonajes = { nav.navigate("personajes") },
                onPeliculas = { nav.navigate("peliculas") }
            )
        }
        composable("personajes") {
            PersonajesScreen(
                onVolver = { nav.popBackStack() },
                onDetalle = { id -> nav.navigate("detalle/$id") }
            )
        }
        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: return@composable
            DetalleScreen(id = id, onVolver = { nav.popBackStack() })
        }
        composable("peliculas") {
            PeliculasScreen(onVolver = { nav.popBackStack() })
        }
    }
}
