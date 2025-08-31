package com.example.app.data

import androidx.compose.ui.graphics.Color
import com.example.app.ui.theme.NeonYellow

object Repositorio {
    
    var categorias = mutableListOf(
        Categoria("1", "Saludos", Color(0xFF2196F3), "👋", "👋"),
        Categoria("2", "Familia", Color(0xFF4CAF50), "👨‍👩‍👧‍👦", "👨‍👩‍👧‍👦"),
        Categoria("3", "Emociones", Color(0xFFFF9800), "😊", "😊"),
        Categoria("4", "Colores", Color(0xFF9C27B0), "🎨", "🎨"),
        Categoria("5", "Números", Color(0xFF607D8B), "🔢", "🔢"),
        Categoria("6", "Animales", Color(0xFF795548), "🐾", "🐾"),
        Categoria("7", "Alimentos", Color(0xFFFF5722), "🥗", "🥗"),
        Categoria("8", "Profesiones", Color(0xFF3F51B5), "💼", "💼"),
        Categoria("9", "Ciudades", NeonYellow, "🏙️", "🏙️"),
        Categoria("10", "Países", NeonYellow, "🌎", "🌎"),
        Categoria("11", "Departamentos", NeonYellow, "🗺️", "🗺️"),
        Categoria("12", "Medios de transporte", NeonYellow, "🚌", "🚌"),
        Categoria("13", "Dependencias del Gobierno", NeonYellow, "🏛️", "🏛️"),
        Categoria("14", "Mis Videos", NeonYellow, "📱", "📱"),
        Categoria(
            "15",
            "Asignaturas",
            Color(0xFF8BC34A),
            "📚",
            "📚",
            subcategorias = listOf(
                Categoria("15-1", "Biología", Color(0xFFC8E6C9), "🧬", "🧬"),
                Categoria("15-2", "Ciencias Naturales", Color(0xFFA5D6A7), "🌱", "🌱"),
                Categoria("15-3", "Español", Color(0xFFFFCDD2), "📖", "📖"),
                Categoria("15-4", "Filosofía", Color(0xFFD1C4E9), "🤔", "🤔"),
                Categoria("15-5", "Física", Color(0xFFBBDEFB), "🔬", "🔬"),
                Categoria("15-6", "Matemáticas", Color(0xFFB39DDB), "➗", "➗"),
                Categoria("15-7", "Química", Color(0xFFFFF9C4), "⚗️", "⚗️"),
                Categoria("15-8", "Sociales", Color(0xFFFFE082), "🌍", "🌍")
            )
        )
    ).toMutableList()
    
    val videos = mutableListOf<Video>()
    
    init {
        // Inicializamos sin videos de prueba. Se poblarán con videos reales de Cloudinary.
    }
    
    // Obtener videos por categoría (incluyendo subcategorías)
    fun obtenerVideosPorCategoria(categoriaId: String): List<Video> {
        // Primero buscar en categorías principales
        val videosCategoria = videos.filter { it.categoria.id == categoriaId }
        
        // Si no hay videos, buscar en subcategorías
        if (videosCategoria.isEmpty()) {
            val categoria = categorias.find { it.subcategorias?.any { sub -> sub.id == categoriaId } == true }
            if (categoria != null) {
                return videos.filter { it.categoria.id == categoriaId }
            }
        }
        
        return videosCategoria.sortedBy { it.titulo }
    }
    
    // Obtener categoría por ID (incluyendo subcategorías)
    fun obtenerCategoriaPorId(categoriaId: String): Categoria? {
        // Buscar en categorías principales
        val categoria = categorias.find { it.id == categoriaId }
        if (categoria != null) {
            return categoria
        }
        
        // Buscar en subcategorías
        categorias.forEach { categoriaPrincipal ->
            categoriaPrincipal.subcategorias?.forEach { subcategoria ->
                if (subcategoria.id == categoriaId) {
                    return subcategoria
                }
            }
        }
        
        return null
    }
    
    // Obtener categorías ordenadas alfabéticamente
    fun obtenerCategoriasOrdenadas(): List<Categoria> {
        val categoriasPrincipales = categorias
            .filter { it.id != "14" } // Filtrar "Mis Videos" para que no aparezca en la lista principal
            .filter { it.subcategorias == null } // Solo categorías principales
        
        val subcategorias = categorias
            .filter { it.subcategorias != null }
            .flatMap { it.subcategorias ?: emptyList() }
        
        return (categoriasPrincipales + subcategorias)
            .sortedBy { it.nombre.lowercase() } // Ordenar alfabéticamente ignorando mayúsculas/minúsculas
    }
    
    // Obtener subcategorías ordenadas alfabéticamente
    fun obtenerSubcategoriasOrdenadas(categoriaId: String): List<Categoria> {
        val categoria = categorias.find { it.id == categoriaId }
        return categoria?.subcategorias
            ?.sortedBy { it.nombre.lowercase() } // Ordenar alfabéticamente ignorando mayúsculas/minúsculas
            ?: emptyList()
    }
    
    // Obtener todas las categorías incluyendo "Mis Videos" para uso interno
    fun obtenerTodasLasCategorias(): List<Categoria> {
        return categorias.sortedBy { it.nombre.lowercase() }
    }
    
    // Obtener categorías principales (sin subcategorías)
    fun obtenerCategoriasPrincipales(): List<Categoria> {
        return categorias
            .filter { it.id != "14" }
            .filter { it.subcategorias != null } // Solo categorías que tienen subcategorías
            .sortedBy { it.nombre.lowercase() }
    }
    
    fun obtenerVideosOrdenados(ordenamiento: Ordenamiento): List<Video> {
        return when (ordenamiento) {
            Ordenamiento.ALFABETICO -> videos.sortedBy { it.titulo }
            Ordenamiento.FECHA -> videos.sortedByDescending { it.fechaSubida }
            Ordenamiento.DURACION -> videos.sortedBy { it.duracion }
        }
    }
    
    fun obtenerMisVideos(): List<Video> {
        // Obtener videos de la categoría "Mis Videos" (ID: 14)
        return obtenerVideosPorCategoria("14")
    }
    
    // Obtener todos los videos (para la carpeta "Lista de mis videos")
    fun obtenerTodosLosVideos(): List<Video> {
        return videos.sortedBy { it.titulo }
    }
    
    // Obtener solo videos marcados como favoritos
    fun obtenerVideosFavoritos(): List<Video> {
        return videos.filter { it.esFavorito }.sortedBy { it.titulo }
    }
    
    // Mover un video a una nueva categoría (crear copia)
    fun moverVideo(videoId: String, nuevaCategoriaId: String): Boolean {
        val video = videos.find { it.id == videoId }
        val nuevaCategoria = obtenerCategoriaPorId(nuevaCategoriaId)
        
        if (video != null && nuevaCategoria != null) {
            // Crear una nueva instancia del video con la nueva categoría
            val videoCopia = video.copy(
                id = "${video.id}_copia_${System.currentTimeMillis()}", // ID único para la copia
                categoria = nuevaCategoria,
                categoriaOriginal = video.categoria.id
            )
            
            // Agregar la copia a la lista (no reemplazar el original)
            videos.add(videoCopia)
            return true
        }
        return false
    }
    
    // Mover múltiples videos a una nueva categoría (crear copias)
    fun moverVideos(videoIds: List<String>, nuevaCategoriaId: String): Int {
        var videosCopiados = 0
        videoIds.forEach { videoId ->
            if (moverVideo(videoId, nuevaCategoriaId)) {
                videosCopiados++
            }
        }
        return videosCopiados
    }
    
    // Eliminar múltiples videos
    fun eliminarVideos(videoIds: List<String>): Int {
        var videosEliminados = 0
        videoIds.forEach { videoId ->
            if (videos.removeIf { it.id == videoId }) {
                videosEliminados++
            }
        }
        return videosEliminados
    }
    
    // Obtener categorías disponibles para mover videos (excluyendo la actual)
    fun obtenerCategoriasDisponibles(categoriaActualId: String): List<Categoria> {
        val todasLasCategorias = mutableListOf<Categoria>()
        
        // Agregar categorías principales
        categorias.forEach { categoria ->
            if (categoria.id != categoriaActualId) {
                todasLasCategorias.add(categoria)
            }
            // Agregar subcategorías
            categoria.subcategorias?.forEach { subcategoria ->
                if (subcategoria.id != categoriaActualId) {
                    todasLasCategorias.add(subcategoria)
                }
            }
        }
        
        return todasLasCategorias
    }
    
    fun buscarVideos(query: String): List<Video> {
        return videos.filter { 
            it.titulo.contains(query, ignoreCase = true) || 
            it.descripcion.contains(query, ignoreCase = true) ||
            it.categoria.nombre.contains(query, ignoreCase = true)
        }
    }

    // Crear una nueva categoría
    fun crearNuevaCategoria(nombre: String, color: Color, icono: String, emoticono: String, imagenUrl: String? = null, imagenPersonalizada: String? = null, usarImagenPersonalizada: Boolean = false, categoriaPadreId: String? = null): Categoria {
        val nuevoId = if (categoriaPadreId != null) {
            "${categoriaPadreId}-${System.currentTimeMillis()}"
        } else {
            (categorias.size + 1).toString()
        }
        
        val nuevaCategoria = Categoria(nuevoId, nombre, color, icono, emoticono, imagenUrl, imagenPersonalizada, usarImagenPersonalizada)
        
        if (categoriaPadreId != null) {
            // Crear como subcategoría
            val categoriaPadreIndex = categorias.indexOfFirst { it.id == categoriaPadreId }
            if (categoriaPadreIndex != -1) {
                val categoriaPadre = categorias[categoriaPadreIndex]
                val subcategoriasActualizadas = categoriaPadre.subcategorias?.toMutableList() ?: mutableListOf()
                subcategoriasActualizadas.add(nuevaCategoria)
                categorias[categoriaPadreIndex] = categoriaPadre.copy(subcategorias = subcategoriasActualizadas)
            }
        } else {
            // Crear como categoría principal
            categorias.add(nuevaCategoria)
        }
        
        // Ordenar alfabéticamente
        categorias.sortBy { it.nombre.lowercase() }
        return nuevaCategoria
    }
    
    // Editar una categoría existente
    fun editarCategoria(categoriaId: String, nombre: String, color: Color, emoticono: String, imagenUrl: String?, imagenPersonalizada: String?, usarImagenPersonalizada: Boolean): Boolean {
        if (categoriaId == "14") return false // No permitir editar "Mis Videos"
        
        // Buscar en categorías principales
        val categoriaIndex = categorias.indexOfFirst { it.id == categoriaId }
        if (categoriaIndex != -1) {
            val categoria = categorias[categoriaIndex]
            val categoriaActualizada = categoria.copy(
                nombre = nombre,
                color = color,
                emoticono = emoticono,
                imagenUrl = imagenUrl,
                imagenPersonalizada = imagenPersonalizada,
                usarImagenPersonalizada = usarImagenPersonalizada
            )
            categorias[categoriaIndex] = categoriaActualizada
            // Ordenar alfabéticamente
            categorias.sortBy { it.nombre.lowercase() }
            return true
        }
        
        // Buscar en subcategorías
        categorias.forEachIndexed { indexPrincipal, categoriaPrincipal ->
            categoriaPrincipal.subcategorias?.forEachIndexed { indexSub, subcategoria ->
                if (subcategoria.id == categoriaId) {
                    val subcategoriaActualizada = subcategoria.copy(
                        nombre = nombre,
                        color = color,
                        emoticono = emoticono,
                        imagenUrl = imagenUrl,
                        imagenPersonalizada = imagenPersonalizada,
                        usarImagenPersonalizada = usarImagenPersonalizada
                    )
                    val subcategoriasActualizadas = categoriaPrincipal.subcategorias?.toMutableList() ?: mutableListOf()
                    subcategoriasActualizadas[indexSub] = subcategoriaActualizada
                    categorias[indexPrincipal] = categoriaPrincipal.copy(subcategorias = subcategoriasActualizadas)
                    return true
                }
            }
        }
        
        return false
    }
    
    // Eliminar una categoría
    fun eliminarCategoria(categoriaId: String): Boolean {
        if (categoriaId == "14") return false // No permitir eliminar "Mis Videos"
        
        // Buscar en categorías principales
        val categoria = categorias.find { it.id == categoriaId }
        if (categoria != null) {
            // Mover todos los videos de esta categoría a "Mis Videos"
            val videosACambiar = videos.filter { it.categoria.id == categoriaId }
            videosACambiar.forEach { video ->
                val categoriaMisVideos = categorias.find { it.id == "14" }
                if (categoriaMisVideos != null) {
                    // Crear una nueva instancia del video con la nueva categoría
                    val videoIndex = videos.indexOf(video)
                    if (videoIndex != -1) {
                        val videoActualizado = video.copy(categoria = categoriaMisVideos)
                        videos[videoIndex] = videoActualizado
                    }
                }
            }
            // Eliminar la categoría
            val eliminado = categorias.removeIf { it.id == categoriaId }
            if (eliminado) {
                // Ordenar alfabéticamente
                categorias.sortBy { it.nombre.lowercase() }
            }
            return eliminado
        }
        
        // Buscar en subcategorías
        categorias.forEachIndexed { indexPrincipal, categoriaPrincipal ->
            categoriaPrincipal.subcategorias?.forEachIndexed { indexSub, subcategoria ->
                if (subcategoria.id == categoriaId) {
                    // Mover todos los videos de esta subcategoría a "Mis Videos"
                    val videosACambiar = videos.filter { it.categoria.id == categoriaId }
                    videosACambiar.forEach { video ->
                        val categoriaMisVideos = categorias.find { it.id == "14" }
                        if (categoriaMisVideos != null) {
                            val videoIndex = videos.indexOf(video)
                            if (videoIndex != -1) {
                                val videoActualizado = video.copy(categoria = categoriaMisVideos)
                                videos[videoIndex] = videoActualizado
                            }
                        }
                    }
                    
                    // Eliminar la subcategoría
                    val subcategoriasActualizadas = categoriaPrincipal.subcategorias?.toMutableList() ?: mutableListOf()
                    subcategoriasActualizadas.removeAt(indexSub)
                    categorias[indexPrincipal] = categoriaPrincipal.copy(subcategorias = subcategoriasActualizadas)
                    return true
                }
            }
        }
        
        return false
    }
    
    // Editar nombre de un video
    fun editarNombreVideo(videoId: String, nuevoNombre: String): Boolean {
        val videoIndex = videos.indexOfFirst { it.id == videoId }
        if (videoIndex != -1) {
            val video = videos[videoIndex]
            val videoActualizado = video.copy(titulo = nuevoNombre)
            videos[videoIndex] = videoActualizado
            return true
        }
        return false
    }
    
    // Cambiar estado de favorito
    fun cambiarEstadoFavorito(videoId: String): Boolean {
        val videoIndex = videos.indexOfFirst { it.id == videoId }
        if (videoIndex != -1) {
            val video = videos[videoIndex]
            val videoActualizado = video.copy(esFavorito = !video.esFavorito)
            videos[videoIndex] = videoActualizado
            return true
        }
        return false
    }
    
    // Configuración de rotación automática
    private var rotacionAutomaticaHabilitada = false
    
    fun obtenerRotacionAutomatica(): Boolean {
        return rotacionAutomaticaHabilitada
    }
    
    fun cambiarRotacionAutomatica(habilitada: Boolean) {
        rotacionAutomaticaHabilitada = habilitada
    }
    
    // Sistema de favoritos para categorías
    private var categoriasFavoritas = mutableSetOf<String>()
    
    fun obtenerCategoriasFavoritas(): Set<String> {
        return categoriasFavoritas.toSet()
    }
    
    fun cambiarEstadoFavoritoCategoria(categoriaId: String): Boolean {
        return if (categoriasFavoritas.contains(categoriaId)) {
            categoriasFavoritas.remove(categoriaId)
            false
        } else {
            categoriasFavoritas.add(categoriaId)
            true
        }
    }
    
    fun esCategoriaFavorita(categoriaId: String): Boolean {
        return categoriasFavoritas.contains(categoriaId)
    }
} 