package com.example.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.app.data.Categoria
import com.example.app.data.Repositorio
import com.example.app.data.Video
import android.content.Intent
import okhttp3.*
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import okhttp3.RequestBody.Companion.asRequestBody

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubirVideoScreen(
    onBackClick: () -> Unit,
    onVideoSubido: () -> Unit
) {
    var titulo by remember { mutableStateOf(TextFieldValue("")) }
    var descripcion by remember { mutableStateOf(TextFieldValue("")) }
    var urlVideo by remember { mutableStateOf(TextFieldValue("")) }
    var urlThumbnail by remember { mutableStateOf(TextFieldValue("")) }
    var categoriaSeleccionada by remember { mutableStateOf<Categoria?>(null) }
    var duracion by remember { mutableStateOf(TextFieldValue("")) }
    var autor by remember { mutableStateOf(TextFieldValue("")) }
    var videoSeleccionado by remember { mutableStateOf<Uri?>(null) }
    var mostrarSelectorCategoria by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var mensajeExito by remember { mutableStateOf<String?>(null) }
    var imagenSeleccionada by remember { mutableStateOf<Uri?>(null) }
    
    val context = LocalContext.current
    
    // Launcher para seleccionar video desde la galería o archivos compatibles
    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                videoSeleccionado = uri
                urlVideo = TextFieldValue(uri.toString())
                urlThumbnail = TextFieldValue(uri.toString())
                val nombreArchivo = uri.lastPathSegment ?: "Video"
                mensajeExito = "✅ Video seleccionado: $nombreArchivo"
                mensajeError = null
            } catch (e: Exception) {
                mensajeError = "Error al procesar el video: ${e.message}"
            }
        } else {
            mensajeError = "No se seleccionó ningún video"
        }
    }
    // Launcher para solicitar permisos
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permiso concedido, intentar seleccionar video
            videoLauncher.launch("video/*")
        } else {
            mensajeError = "Se necesita permiso para acceder a la galería"
        }
    }
    
    // Solicitar permisos de almacenamiento al entrar a la pantalla (solo la primera vez)
    LaunchedEffect(Unit) {
        val hasReadExternalStorage = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val hasReadMediaVideo = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_VIDEO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasReadExternalStorage && !hasReadMediaVideo) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.READ_MEDIA_VIDEO)
            } else {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }
    
    // Selector de imagen
    val imagenLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imagenSeleccionada = uri
            mensajeExito = "✅ Imagen seleccionada"
        }
    }
    
    // Función para verificar permisos y seleccionar video
    fun seleccionarVideo() {
        mensajeError = "Intentando abrir la galería..."
        try {
            val hasReadExternalStorage = ContextCompat.checkSelfPermission(
                context, 
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            val hasReadMediaVideo = ContextCompat.checkSelfPermission(
                context, 
                Manifest.permission.READ_MEDIA_VIDEO
            ) == PackageManager.PERMISSION_GRANTED
            when {
                hasReadExternalStorage || hasReadMediaVideo -> {
                    // Permisos concedidos, abrir selector de videos
                    try {
                        videoLauncher.launch("video/*")
                    } catch (e: Exception) {
                        mensajeError = "Error al abrir la galería: ${e.message}"
                    }
                }
                else -> {
                    // Solicitar permisos
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.READ_MEDIA_VIDEO)
                        } else {
                            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                        }
                    } catch (e: Exception) {
                        mensajeError = "No se pueden solicitar permisos: ${e.message}"
                    }
                }
            }
        } catch (e: Exception) {
            mensajeError = "Error inesperado: ${e.message}"
        }
    }
    
    fun uriToFile(uri: Uri, context: android.content.Context): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File.createTempFile("upload", null, context.cacheDir)
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return file
    }

    fun uploadToCloudinary(
        file: File,
        cloudName: String,
        uploadPreset: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val url = "https://api.cloudinary.com/v1_1/$cloudName/auto/upload"
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", file.name, file.asRequestBody())
            .addFormDataPart("upload_preset", uploadPreset)
            .build()
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()
        OkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onError(e.message ?: "Error desconocido")
            }
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    val url = JSONObject(responseBody ?: "").getString("secure_url")
                    onSuccess(url)
                } else {
                    onError("Error: ${response.code} - ${response.message}")
                }
            }
        })
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subir Video") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mensajes de estado
            mensajeError?.let { error ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            
            mensajeExito?.let { exito ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Éxito",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = exito,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            // Paso 1: Seleccionar categoría
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Paso 1: Seleccionar Categoría",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Selector de categoría
                    OutlinedTextField(
                        value = TextFieldValue(categoriaSeleccionada?.nombre ?: "Toca para seleccionar categoría"),
                        onValueChange = { },
                        label = { Text("Categoría") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { mostrarSelectorCategoria = true }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    "Seleccionar categoría"
                                )
                            }
                        }
                    )
                }
            }
            
            // Solo mostrar el resto si se seleccionó una categoría
            if (categoriaSeleccionada != null) {
                // Paso 2: Información del video
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Paso 2: Información del Video",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Título
                        OutlinedTextField(
                            value = titulo,
                            onValueChange = { titulo = it },
                            label = { Text("Título del video") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Descripción
                        OutlinedTextField(
                            value = descripcion,
                            onValueChange = { descripcion = it },
                            label = { Text("Descripción") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Duración
                        OutlinedTextField(
                            value = duracion,
                            onValueChange = { duracion = it },
                            label = { Text("Duración (ej: 2:30)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Autor
                        OutlinedTextField(
                            value = autor,
                            onValueChange = { autor = it },
                            label = { Text("Autor") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                
                // Paso 3: Seleccionar video
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Paso 3: Seleccionar Video",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Botón para seleccionar video desde galería
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { seleccionarVideo() },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = "Seleccionar video",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = "📱 Seleccionar Video",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Toca para elegir un video desde tu galería",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        
                        // Mostrar video seleccionado
                        videoSeleccionado?.let { uri ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        text = "✅ Video seleccionado:",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = uri.lastPathSegment ?: "Video",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        
                        // URLs (se auto-completan si se selecciona video)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = urlVideo,
                            onValueChange = { urlVideo = it },
                            label = { Text("URL del video (opcional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = urlThumbnail,
                            onValueChange = { urlThumbnail = it },
                            label = { Text("URL del thumbnail (opcional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                
                // Paso 4: Seleccionar imagen
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Paso 4: Seleccionar Imagen",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Botón para seleccionar imagen
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { imagenLauncher.launch("image/*") },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = "Seleccionar imagen",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = "🖼️ Seleccionar Imagen",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Toca para elegir una imagen desde tu galería",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        
                        // Mostrar imagen seleccionada
                        imagenSeleccionada?.let { uri ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        text = "✅ Imagen seleccionada:",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = uri.lastPathSegment ?: "Imagen",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Botón de guardar
                Button(
                    onClick = {
                        if (titulo.text.isNotBlank()) {
                            if (videoSeleccionado != null && imagenSeleccionada != null) {
                                val fileVideo = uriToFile(videoSeleccionado!!, context)
                                val fileImagen = uriToFile(imagenSeleccionada!!, context)
                                uploadToCloudinary(
                                    fileVideo,
                                    "TU_CLOUD_NAME", // <--- pon aquí tu cloud name de Cloudinary
                                    "TU_UPLOAD_PRESET", // <--- pon aquí tu upload preset unsigned
                                    onSuccess = { urlVideoCloudinary ->
                                        uploadToCloudinary(
                                            fileImagen,
                                            "TU_CLOUD_NAME",
                                            "TU_UPLOAD_PRESET",
                                            onSuccess = { urlImagenCloudinary ->
                                                val nuevoVideo = Video(
                                                    id = (Repositorio.videos.size + 1).toString(),
                                                    titulo = titulo.text,
                                                    descripcion = descripcion.text,
                                                    urlVideo = urlVideoCloudinary,
                                                    urlThumbnail = urlImagenCloudinary,
                                                    categoria = categoriaSeleccionada!!,
                                                    duracion = duracion.text.ifBlank { "0:00" },
                                                    fechaSubida = "Hoy",
                                                    autor = autor.text.ifBlank { "Usuario" }
                                                )
                                                (Repositorio.videos as MutableList).add(nuevoVideo)
                                                Repositorio.videos.sortBy { it.titulo }
                                                onVideoSubido()
                                                onBackClick()
                                            },
                                            onError = { error -> mensajeError = error }
                                        )
                                    },
                                    onError = { error -> mensajeError = error }
                                )
                            } else {
                                mensajeError = "Selecciona un video y una imagen para subir"
                            }
                        } else {
                            mensajeError = "Por favor, ingresa un título para el video"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = titulo.text.isNotBlank()
                ) {
                    Text("Guardar Video en ${categoriaSeleccionada?.nombre}")
                }
            }
        }
        
        // Diálogo para seleccionar categoría
        if (mostrarSelectorCategoria) {
            AlertDialog(
                onDismissRequest = { mostrarSelectorCategoria = false },
                title = { Text("Seleccionar Categoría") },
                text = {
                    LazyColumn {
                        items(Repositorio.categorias) { categoria ->
                            ListItem(
                                headlineContent = { Text(categoria.nombre) },
                                leadingContent = { Text(categoria.icono) },
                                modifier = Modifier.clickable {
                                    categoriaSeleccionada = categoria
                                    mostrarSelectorCategoria = false
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { mostrarSelectorCategoria = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
} 