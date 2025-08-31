package com.example.app.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.app.data.Pantalla
import com.example.app.data.Repositorio
import com.example.app.ui.screens.BuscarScreen
import com.example.app.ui.screens.CategoriasScreen
import com.example.app.ui.screens.InicioScreen
import com.example.app.ui.screens.SubirVideoScreen
import com.example.app.ui.screens.VideoDetalleScreen
import com.example.app.ui.screens.VideosPorCategoriaScreen
import com.example.app.ui.screens.GestionarVideosScreen
import com.example.app.ui.screens.CategoriasSecundariasScreen
import com.example.app.ui.screens.JuegoMemoramaScreen
import com.example.app.ui.screens.JuegoAdivinaScreen
import com.example.app.ui.screens.JuegosScreen
import com.example.app.ui.screens.ListaMisVideosScreen
import com.example.app.ui.screens.MisVideosFavoritosScreen
import com.example.app.ui.screens.EstadisticasScreen
import com.example.app.ui.screens.WelcomeScreen
import com.example.app.ui.screens.BackupScreen
import com.example.app.ui.screens.ConfiguracionRotacionScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        // Pantalla de bienvenida
        composable("welcome") {
            WelcomeScreen(
                onWelcomeComplete = {
                    navController.navigate(Pantalla.Inicio.ruta) {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }
        
        composable(Pantalla.Inicio.ruta) {
            InicioScreen(
                onVideoClick = { videoId ->
                    when (videoId) {
                        "mis_videos" -> {
                            navController.navigate(Pantalla.VideosPorCategoria.crearRuta("14"))
                        }
                        "lista_mis_videos" -> {
                            navController.navigate("lista_mis_videos")
                        }
                        "mis_videos_favoritos" -> {
                            navController.navigate("mis_videos_favoritos")
                        }
                        "estadisticas" -> {
                            navController.navigate("estadisticas")
                        }
                        else -> {
                            navController.popBackStack()
                        }
                    }
                },
                onSearchClick = {
                    navController.navigate(Pantalla.Buscar.ruta)
                },
                onCategoriasClick = {
                    navController.navigate(Pantalla.Categorias.ruta)
                },
                onSubirVideoClick = {
                    navController.navigate(Pantalla.SubirVideo.ruta)
                },
                onGestionarVideosClick = {
                    navController.navigate(Pantalla.GestionarVideos.ruta)
                },
                onJuegosClick = {
                    navController.navigate(Pantalla.Juegos.ruta)
                },
                onBackupClick = {
                    navController.navigate("backup")
                },
                onConfiguracionRotacionClick = {
                    navController.navigate("configuracion_rotacion")
                }
            )
        }
        
        composable(Pantalla.Categorias.ruta) {
            CategoriasScreen(
                onCategoriaClick = { categoriaId ->
                    val categoria = Repositorio.categorias.find { it.id == categoriaId }
                    if (categoria != null && categoria.subcategorias != null) {
                        navController.navigate("subcategorias/${categoria.id}")
                    } else {
                        navController.navigate(Pantalla.VideosPorCategoria.crearRuta(categoriaId))
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Pantalla.VideoDetalle.ruta,
            arguments = listOf(
                navArgument("videoId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getString("videoId") ?: ""
            VideoDetalleScreen(
                videoId = videoId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Pantalla.VideosPorCategoria.ruta,
            arguments = listOf(
                navArgument("categoriaId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val categoriaId = backStackEntry.arguments?.getString("categoriaId") ?: ""
            VideosPorCategoriaScreen(
                categoriaId = categoriaId,
                onVideoClick = { videoId ->
                    navController.navigate(Pantalla.VideoDetalle.crearRuta(videoId))
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Pantalla.Buscar.ruta) {
            BuscarScreen(
                onVideoClick = { videoId ->
                    navController.navigate(Pantalla.VideoDetalle.crearRuta(videoId))
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onFavoriteClick = { videoId ->
                    // Implementar la lógica para marcar/desmarcar como favorito
                    Repositorio.cambiarEstadoFavorito(videoId)
                }
            )
        }
        
        composable(Pantalla.SubirVideo.ruta) {
            SubirVideoScreen(
                onBackClick = { navController.popBackStack() },
                onVideoSubido = { navController.popBackStack() }
            )
        }
        
        composable(Pantalla.GestionarVideos.ruta) {
            GestionarVideosScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSubirVideoClick = {
                    navController.navigate(Pantalla.SubirVideo.ruta)
                },
                onVideoClick = { videoId ->
                    navController.navigate(Pantalla.VideoDetalle.crearRuta(videoId))
                }
            )
        }
        
        // Nueva pantalla para Lista de Mis Videos (todos los videos)
        composable("lista_mis_videos") {
            ListaMisVideosScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onVideoClick = { videoId ->
                    navController.navigate(Pantalla.VideoDetalle.crearRuta(videoId))
                }
            )
        }
        
        // Nueva pantalla para Mis Videos Favoritos
        composable("mis_videos_favoritos") {
            MisVideosFavoritosScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onVideoClick = { videoId ->
                    navController.navigate(Pantalla.VideoDetalle.crearRuta(videoId))
                }
            )
        }
        
        // Nueva pantalla para Estadísticas y Progreso
        composable("estadisticas") {
            EstadisticasScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        // Nueva pantalla para Copia de Seguridad
        composable("backup") {
            BackupScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        // Nueva pantalla para Configuración de Rotación
        composable("configuracion_rotacion") {
            ConfiguracionRotacionScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = "subcategorias/{categoriaId}",
            arguments = listOf(navArgument("categoriaId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoriaId = backStackEntry.arguments?.getString("categoriaId") ?: ""
            val categoria = Repositorio.categorias.find { it.id == categoriaId }
            if (categoria != null) {
                CategoriasSecundariasScreen(
                    categoriaPrincipal = categoria,
                    onCategoriaSecundariaClick = { subcategoriaId ->
                        navController.navigate(Pantalla.VideosPorCategoria.crearRuta(subcategoriaId))
                    }
                )
            }
        }

        composable(Pantalla.JuegoMemorama.ruta) {
            JuegoMemoramaScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Pantalla.JuegoAdivina.ruta) {
            JuegoAdivinaScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Pantalla.Juegos.ruta) {
            JuegosScreen(
                onMemoramaClick = { navController.navigate(Pantalla.JuegoMemorama.ruta) },
                onAdivinaClick = { navController.navigate(Pantalla.JuegoAdivina.ruta) },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
} 