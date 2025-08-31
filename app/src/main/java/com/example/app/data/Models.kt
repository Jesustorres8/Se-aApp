package com.example.app.data

import androidx.compose.ui.graphics.Color

data class Video(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val urlVideo: String,
    val urlThumbnail: String,
    val categoria: Categoria,
    val duracion: String,
    val fechaSubida: String,
    val autor: String,
    var esFavorito: Boolean = false,
    val categoriaOriginal: String = "" // ID de la categoría original
)

data class Categoria(
    val id: String,
    val nombre: String,
    val color: Color,
    val icono: String,
    val emoticono: String = "📁",
    val imagenUrl: String? = null,
    val imagenPersonalizada: String? = null, // Para imágenes subidas por el usuario
    val usarImagenPersonalizada: Boolean = false, // Para alternar entre emoticono e imagen
    val subcategorias: List<Categoria>? = null
)

enum class Ordenamiento {
    ALFABETICO,
    FECHA,
    DURACION
}

sealed class Pantalla(val ruta: String) {
    object Inicio : Pantalla("inicio")
    object Categorias : Pantalla("categorias")
    object VideoDetalle : Pantalla("video_detalle/{videoId}") {
        fun crearRuta(videoId: String) = "video_detalle/$videoId"
    }
    object VideosPorCategoria : Pantalla("videos_categoria/{categoriaId}") {
        fun crearRuta(categoriaId: String) = "videos_categoria/$categoriaId"
    }
    object SubirVideo : Pantalla("subir_video")
    object Buscar : Pantalla("buscar")
    object GestionarVideos : Pantalla("gestionar_videos")
    object JuegoMemorama : Pantalla("juego_memorama")
    object JuegoAdivina : Pantalla("juego_adivina")
    object Juegos : Pantalla("juegos")
} 