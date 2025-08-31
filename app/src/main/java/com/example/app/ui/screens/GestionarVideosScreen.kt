package com.example.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app.data.Repositorio
import com.example.app.data.Video
import com.example.app.data.Ordenamiento
import com.example.app.ui.components.VideoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionarVideosScreen(
    onBackClick: () -> Unit,
    onSubirVideoClick: () -> Unit,
    onVideoClick: (String) -> Unit
) {
    var mostrarDialogoBorrar by remember { mutableStateOf<String?>(null) }
    var ordenamiento by remember { mutableStateOf(Ordenamiento.ALFABETICO) }
    var mostrarMenuOrdenamiento by remember { mutableStateOf(false) }
    var modoSeleccion by remember { mutableStateOf(false) }
    var videosSeleccionados by remember { mutableStateOf(mutableSetOf<String>()) }
    var mostrarDialogoEliminarMultiple by remember { mutableStateOf(false) }
    
    val videos = remember(ordenamiento) {
        when (ordenamiento) {
            Ordenamiento.ALFABETICO -> Repositorio.videos.sortedWith(compareByDescending<Video> { it.esFavorito }.thenBy { it.titulo })
            Ordenamiento.FECHA -> Repositorio.videos.sortedByDescending { it.fechaSubida }
            Ordenamiento.DURACION -> Repositorio.videos.sortedBy { it.duracion }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestionar Videos") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                },
                actions = {
                    if (modoSeleccion) {
                        // Botón para seleccionar todos
                        IconButton(
                            onClick = {
                                if (videosSeleccionados.size == videos.size) {
                                    videosSeleccionados.clear()
                                } else {
                                    videosSeleccionados.addAll(videos.map { it.id })
                                }
                            }
                        ) {
                            Icon(
                                if (videosSeleccionados.size == videos.size) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                "Seleccionar todos"
                            )
                        }
                        
                        // Botón para eliminar videos seleccionados
                        if (videosSeleccionados.isNotEmpty()) {
                            IconButton(onClick = { mostrarDialogoEliminarMultiple = true }) {
                                Icon(Icons.Default.Delete, "Eliminar videos")
                            }
                        }
                    }
                    
                    // Botón para activar modo selección
                    IconButton(
                        onClick = { 
                            modoSeleccion = !modoSeleccion
                            if (!modoSeleccion) videosSeleccionados.clear()
                        }
                    ) {
                        Icon(
                            if (modoSeleccion) Icons.Default.Close else Icons.Default.CheckBox,
                            "Modo selección"
                        )
                    }
                    
                    IconButton(onClick = onSubirVideoClick) {
                        Icon(Icons.Default.Add, "Agregar video")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column {
            if (modoSeleccion && videosSeleccionados.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${videosSeleccionados.size} video${if (videosSeleccionados.size != 1) "s" else ""} seleccionado${if (videosSeleccionados.size != 1) "s" else ""}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Estadísticas
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "📊 Estadísticas",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Total de videos: ${Repositorio.videos.size}",
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Categorías con videos: ${Repositorio.categorias.count { categoria -> 
                                    Repositorio.videos.any { it.categoria.id == categoria.id }
                                }}",
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Videos favoritos: ${Repositorio.videos.count { it.esFavorito }}",
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Botón para agregar video
                    Button(
                        onClick = onSubirVideoClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Agregar video",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Agregar Nuevo Video")
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Mis Videos (${Repositorio.videos.size})",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                if (Repositorio.videos.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "📱",
                                    fontSize = 48.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No hay videos aún",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Toca 'Agregar Nuevo Video' para comenzar",
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(videos) { video ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                if (modoSeleccion) {
                                    Checkbox(
                                        checked = videosSeleccionados.contains(video.id),
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                videosSeleccionados.add(video.id)
                                            } else {
                                                videosSeleccionados.remove(video.id)
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = video.titulo, style = MaterialTheme.typography.titleMedium)
                                    Text(text = video.descripcion, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = "Categoría: ${video.categoria.nombre}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                
                                if (!modoSeleccion) {
                                    IconButton(onClick = { 
                                        Repositorio.cambiarEstadoFavorito(video.id)
                                    }) {
                                        Icon(
                                            imageVector = if (video.esFavorito) Icons.Filled.Star else Icons.Default.StarBorder,
                                            contentDescription = "Favorito"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
            
            // Diálogo de confirmación para borrar
            mostrarDialogoBorrar?.let { videoId ->
                val video = Repositorio.videos.find { it.id == videoId }
                AlertDialog(
                    onDismissRequest = { mostrarDialogoBorrar = null },
                    title = { Text("Confirmar eliminación") },
                    text = { 
                        Text("¿Estás seguro de que quieres eliminar el video '${video?.titulo}'? Esta acción no se puede deshacer.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                Repositorio.videos.removeIf { it.id == videoId }
                                mostrarDialogoBorrar = null
                            }
                        ) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarDialogoBorrar = null }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
            
            // Diálogo de confirmación para eliminar múltiples videos
            if (mostrarDialogoEliminarMultiple) {
                AlertDialog(
                    onDismissRequest = { mostrarDialogoEliminarMultiple = false },
                    title = { Text("Confirmar eliminación") },
                    text = { 
                        Text("¿Estás seguro de que quieres eliminar ${videosSeleccionados.size} video${if (videosSeleccionados.size != 1) "s" else ""}? Esta acción no se puede deshacer.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val videosEliminados = Repositorio.eliminarVideos(videosSeleccionados.toList())
                                videosSeleccionados.clear()
                                modoSeleccion = false
                                mostrarDialogoEliminarMultiple = false
                            }
                        ) {
                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarDialogoEliminarMultiple = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
} 