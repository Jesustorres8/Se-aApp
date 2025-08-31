package com.example.app.ui.screens

import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoveToInbox
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.app.data.Repositorio
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import com.example.app.ui.components.RotacionAutomaticaDialog
import android.app.Activity
import android.content.pm.ActivityInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetalleScreen(
    videoId: String,
    onBackClick: () -> Unit
) {
    val video = Repositorio.videos.find { it.id == videoId }
    val context = LocalContext.current
    val activity = context as? Activity
    
    // Estados para los diálogos
    var mostrarDialogoMover by remember { mutableStateOf(false) }
    var mostrarDialogoEditar by remember { mutableStateOf(false) }
    var mostrarDialogoConfirmarBorrar by remember { mutableStateOf(false) }
    var mostrarDialogoRotacion by remember { mutableStateOf(false) }
    var nuevaCategoriaId by remember { mutableStateOf("") }
    var nuevoNombre by remember { mutableStateOf(TextFieldValue("")) }
    
    // Estado para la rotación automática
    var rotacionAutomatica by remember { 
        mutableStateOf(Repositorio.obtenerRotacionAutomatica()) 
    }
    
    // Función para controlar la rotación
    fun cambiarRotacion(activar: Boolean) {
        rotacionAutomatica = activar
        Repositorio.cambiarRotacionAutomatica(activar)
        if (activar) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
    
    if (video == null) {
        // Video no encontrado
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Video no encontrado")
        }
        return
    }
    
    // ExoPlayer
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(video.urlVideo)
            setMediaItem(mediaItem)
            prepare()
            
            // Agregar listener para detectar cuando el video comienza a reproducirse
            addListener(object : androidx.media3.common.Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == androidx.media3.common.Player.STATE_READY) {
                        // El video está listo para reproducirse
                        if (rotacionAutomatica) {
                            // Activar rotación automática si está habilitada
                            cambiarRotacion(true)
                        }
                    }
                }
                
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying && rotacionAutomatica) {
                        // El video comenzó a reproducirse y la rotación automática está habilitada
                        cambiarRotacion(true)
                    }
                }
            })
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
            // Restaurar orientación al salir
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
    
    // Efecto para activar rotación automática al abrir la pantalla si está habilitada
    LaunchedEffect(Unit) {
        if (Repositorio.obtenerRotacionAutomatica()) {
            // Pequeño delay para asegurar que la pantalla esté completamente cargada
            delay(500)
            cambiarRotacion(true)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = video.titulo,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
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
                    // Botón de rotación automática
                    IconButton(
                        onClick = { 
                            // Solo con un tap se activa/desactiva
                            cambiarRotacion(!rotacionAutomatica)
                        }
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.ScreenRotation,
                                contentDescription = if (rotacionAutomatica) 
                                    "Desactivar rotación automática" 
                                else 
                                    "Activar rotación automática",
                                tint = if (rotacionAutomatica) 
                                    MaterialTheme.colorScheme.primary 
                                else 
                                    MaterialTheme.colorScheme.onSurface
                            )
                            // Indicador visual del estado
                            if (rotacionAutomatica) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(8.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = androidx.compose.foundation.shape.CircleShape
                                        )
                                )
                            }
                        }
                    }
                    
                    // Botón de favorito
                    IconButton(
                        onClick = {
                            Repositorio.cambiarEstadoFavorito(video.id)
                        }
                    ) {
                        Icon(
                            imageVector = if (video.esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (video.esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                            tint = if (video.esFavorito) Color.Red else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Reproductor de video
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                AndroidView(
                    factory = { context ->
                        PlayerView(context).apply {
                            player = exoPlayer
                            layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, 250)
                            useController = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                )
            }
            
            // Información del video
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = video.titulo,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = video.descripcion,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Información adicional del video
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Categoría",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = video.categoria.nombre,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = video.categoria.color
                        )
                    }
                    
                    Column {
                        Text(
                            text = "Duración",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = video.duracion,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    Column {
                        Text(
                            text = "Autor",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = video.autor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Botones de gestión - OCULTOS
                /*
                Text(
                    text = "Gestionar Video",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Botón para editar nombre
                OutlinedButton(
                    onClick = { 
                        nuevoNombre = TextFieldValue(video.titulo)
                        mostrarDialogoEditar = true 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Editar Nombre")
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Botón para mover a otra categoría
                OutlinedButton(
                    onClick = { 
                        nuevaCategoriaId = video.categoria.id
                        mostrarDialogoMover = true 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.MoveToInbox,
                        contentDescription = "Mover",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mover a Otra Categoría")
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Botón para borrar video
                Button(
                    onClick = { mostrarDialogoConfirmarBorrar = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Borrar",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Borrar Video", color = MaterialTheme.colorScheme.onError)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                */
            }
        }
        
        // Diálogo para editar nombre
        if (mostrarDialogoEditar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoEditar = false },
                title = { Text("Editar Nombre del Video") },
                text = {
                    OutlinedTextField(
                        value = nuevoNombre,
                        onValueChange = { nuevoNombre = it },
                        label = { Text("Nuevo nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (nuevoNombre.text.isNotBlank()) {
                                Repositorio.editarNombreVideo(video.id, nuevoNombre.text)
                                mostrarDialogoEditar = false
                            }
                        }
                    ) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { mostrarDialogoEditar = false }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
        
        // Diálogo para mover a otra categoría
        if (mostrarDialogoMover) {
            val categoriasDisponibles = Repositorio.obtenerCategoriasDisponibles(video.categoria.id)
            AlertDialog(
                onDismissRequest = { mostrarDialogoMover = false },
                title = { Text("Mover Video a Otra Categoría") },
                text = {
                    Column {
                        Text(
                            text = "Selecciona la nueva categoría:",
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        categoriasDisponibles.forEach { categoria ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { nuevaCategoriaId = categoria.id }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = categoria.icono,
                                    fontSize = 20.sp,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = categoria.nombre,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (nuevaCategoriaId == categoria.id) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Seleccionado",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (nuevaCategoriaId.isNotBlank()) {
                                Repositorio.moverVideo(video.id, nuevaCategoriaId)
                                mostrarDialogoMover = false
                                onBackClick() // Volver a la pantalla anterior
                            }
                        },
                        enabled = nuevaCategoriaId.isNotBlank()
                    ) {
                        Text("Mover")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { mostrarDialogoMover = false }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
        
        // Diálogo de confirmación para borrar
        if (mostrarDialogoConfirmarBorrar) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoConfirmarBorrar = false },
                title = { Text("Confirmar Eliminación") },
                text = { 
                    Text(
                        "¿Estás seguro de que quieres eliminar el video '${video.titulo}'? " +
                        "Esta acción no se puede deshacer."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            Repositorio.eliminarVideos(listOf(video.id))
                            mostrarDialogoConfirmarBorrar = false
                            onBackClick() // Volver a la pantalla anterior
                        }
                    ) {
                        Text("Eliminar", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { mostrarDialogoConfirmarBorrar = false }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
        
        // Diálogo para configurar rotación automática
        if (mostrarDialogoRotacion) {
            RotacionAutomaticaDialog(
                rotacionAutomatica = rotacionAutomatica,
                onDismissRequest = { mostrarDialogoRotacion = false },
                onToggleRotation = { cambiarRotacion(it) }
            )
        }
    }
} 