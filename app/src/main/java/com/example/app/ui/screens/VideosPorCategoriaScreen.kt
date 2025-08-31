package com.example.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.TextFieldValue
import com.example.app.data.Repositorio
import com.example.app.data.Ordenamiento
import com.example.app.ui.components.VideoCard
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideosPorCategoriaScreen(
    categoriaId: String,
    onVideoClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val categoria = Repositorio.obtenerCategoriaPorId(categoriaId)
    val videos = Repositorio.obtenerVideosPorCategoria(categoriaId)
    var ordenamientoSeleccionado by remember { mutableStateOf(Ordenamiento.ALFABETICO) }
    var mostrarMenuOrdenamiento by remember { mutableStateOf(false) }
    var videoSeleccionadoParaEditar by remember { mutableStateOf<String?>(null) }
    var videoSeleccionadoParaMover by remember { mutableStateOf<String?>(null) }
    var videoSeleccionadoParaEliminar by remember { mutableStateOf<String?>(null) }
    var nuevoNombreVideo by remember { mutableStateOf(TextFieldValue("")) }
    var categoriaSeleccionadaParaMover by remember { mutableStateOf<String?>(null) }
    var queryBusqueda by remember { mutableStateOf("") }
    
    // Filtrar videos según la búsqueda
    val videosFiltrados = remember(queryBusqueda, videos) {
        if (queryBusqueda.isEmpty()) {
            videos
        } else {
            videos.filter { 
                it.titulo.contains(queryBusqueda, ignoreCase = true) ||
                it.descripcion.contains(queryBusqueda, ignoreCase = true) ||
                it.autor.contains(queryBusqueda, ignoreCase = true)
            }
        }
    }
    
    // Obtener videos ordenados y filtrados
    val videosOrdenados = when (ordenamientoSeleccionado) {
        Ordenamiento.ALFABETICO -> videosFiltrados.sortedBy { it.titulo }
        Ordenamiento.FECHA -> videosFiltrados.sortedByDescending { it.fechaSubida }
        Ordenamiento.DURACION -> videosFiltrados.sortedBy { it.duracion }
    }
    
    if (categoria == null) {
        // Categoría no encontrada
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Categoría no encontrada")
        }
        return
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${categoria.icono} ${categoria.nombre}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    // Botón de ordenamiento
                    IconButton(
                        onClick = { mostrarMenuOrdenamiento = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Ordenar videos"
                        )
                    }
                    
                    // Menú desplegable de ordenamiento
                    DropdownMenu(
                        expanded = mostrarMenuOrdenamiento,
                        onDismissRequest = { mostrarMenuOrdenamiento = false }
                    ) {
                        Ordenamiento.values().forEach { ordenamiento ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = when (ordenamiento) {
                                            Ordenamiento.ALFABETICO -> "Alfabético"
                                            Ordenamiento.FECHA -> "Por fecha"
                                            Ordenamiento.DURACION -> "Por duración"
                                        }
                                    )
                                },
                                onClick = {
                                    ordenamientoSeleccionado = ordenamiento
                                    mostrarMenuOrdenamiento = false
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Campo de búsqueda
            OutlinedTextField(
                value = queryBusqueda,
                onValueChange = { queryBusqueda = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("🔍 Buscar videos en ${categoria.nombre}...") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            
            if (videos.isEmpty()) {
                // Pantalla vacía cuando no hay videos en la categoría
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = categoria.icono,
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No hay videos en esta categoría",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Los videos aparecerán aquí cuando se agreguen a '${categoria.nombre}'",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(videosOrdenados) { video ->
                        VideoCard(
                            video = video,
                            onClick = { onVideoClick(video.id) },
                            onFavoriteClick = { Repositorio.cambiarEstadoFavorito(video.id) },
                            onDeleteClick = { videoSeleccionadoParaEliminar = video.id },
                            onEditClick = { 
                                videoSeleccionadoParaEditar = video.id
                                nuevoNombreVideo = TextFieldValue(video.titulo)
                            },
                            onMoveClick = { videoSeleccionadoParaMover = video.id }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
        
        // Diálogo para editar nombre del video
        if (videoSeleccionadoParaEditar != null) {
            val video = videos.find { it.id == videoSeleccionadoParaEditar }
            AlertDialog(
                onDismissRequest = { videoSeleccionadoParaEditar = null },
                title = { Text("Editar Nombre del Video") },
                text = {
                    OutlinedTextField(
                        value = nuevoNombreVideo,
                        onValueChange = { nuevoNombreVideo = it },
                        label = { Text("Nuevo nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (nuevoNombreVideo.text.isNotBlank()) {
                                Repositorio.editarNombreVideo(videoSeleccionadoParaEditar!!, nuevoNombreVideo.text)
                                videoSeleccionadoParaEditar = null
                                nuevoNombreVideo = TextFieldValue("")
                            }
                        },
                        enabled = nuevoNombreVideo.text.isNotBlank()
                    ) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { 
                            videoSeleccionadoParaEditar = null
                            nuevoNombreVideo = TextFieldValue("")
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
        
        // Diálogo para mover video a otra categoría
        if (videoSeleccionadoParaMover != null) {
            val video = videos.find { it.id == videoSeleccionadoParaMover }
            val categoriasDisponibles = Repositorio.categorias.filter { it.id != video?.categoria?.id }
            
            AlertDialog(
                onDismissRequest = { videoSeleccionadoParaMover = null },
                title = { Text("Mover Video a Otra Categoría") },
                text = {
                    Column {
                        Text(
                            text = "Selecciona la nueva categoría para '${video?.titulo}':",
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        categoriasDisponibles.forEach { categoria ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { categoriaSeleccionadaParaMover = categoria.id }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = categoriaSeleccionadaParaMover == categoria.id,
                                    onClick = { categoriaSeleccionadaParaMover = categoria.id }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${categoria.icono} ${categoria.nombre}",
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (categoriaSeleccionadaParaMover != null) {
                                Repositorio.moverVideo(videoSeleccionadoParaMover!!, categoriaSeleccionadaParaMover!!)
                                videoSeleccionadoParaMover = null
                                categoriaSeleccionadaParaMover = null
                            }
                        },
                        enabled = categoriaSeleccionadaParaMover != null
                    ) {
                        Text("Mover")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { 
                            videoSeleccionadoParaMover = null
                            categoriaSeleccionadaParaMover = null
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
        
        // Diálogo de confirmación para eliminar video
        if (videoSeleccionadoParaEliminar != null) {
            val video = videos.find { it.id == videoSeleccionadoParaEliminar }
            AlertDialog(
                onDismissRequest = { videoSeleccionadoParaEliminar = null },
                title = { Text("Eliminar Video") },
                text = { 
                    Text(
                        "¿Estás seguro de que quieres eliminar '${video?.titulo}'? " +
                        "Esta acción no se puede deshacer."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            Repositorio.eliminarVideos(listOf(videoSeleccionadoParaEliminar!!))
                            videoSeleccionadoParaEliminar = null
                        }
                    ) {
                        Text("Eliminar", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { videoSeleccionadoParaEliminar = null }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
