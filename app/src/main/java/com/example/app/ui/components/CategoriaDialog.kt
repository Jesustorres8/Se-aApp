package com.example.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import com.example.app.data.Categoria

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriaDialog(
    categoria: Categoria? = null,
    onDismiss: () -> Unit,
    onSave: (Categoria) -> Unit
) {
    var nombre by remember { mutableStateOf(categoria?.nombre ?: "") }
    var emoticonoSeleccionado by remember { mutableStateOf(categoria?.emoticono ?: "📁") }
    var imagenPersonalizada by remember { mutableStateOf(categoria?.imagenPersonalizada ?: "") }
    var usarImagenPersonalizada by remember { mutableStateOf(categoria?.usarImagenPersonalizada ?: false) }
    var colorSeleccionado by remember { mutableStateOf(categoria?.color ?: Color.Blue) }
    var mostrarOpcionesImagen by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    // Launcher para seleccionar imagen de la galería
    val launcherGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { 
            imagenPersonalizada = it.toString()
            mostrarOpcionesImagen = false
        }
    }
    
    // Actualizar valores cuando cambie la categoría
    LaunchedEffect(categoria) {
        categoria?.let {
            nombre = it.nombre
            emoticonoSeleccionado = it.emoticono
            imagenPersonalizada = it.imagenPersonalizada ?: ""
            usarImagenPersonalizada = it.usarImagenPersonalizada
            colorSeleccionado = it.color
        }
    }
    
    val emoticonos = listOf(
        "📁", "📂", "🎯", "⭐", "🌟", "💎", "🔥", "💧", "🌱", "🌺", "🍀", "🎨", "🎭", "🎪", "🎯", "🎲", "🎮", "🏆", "💡", "🔮", "🌈", "🎊", "🎉", "🎁", "💝", "💖", "💕", "💗", "💓", "💞", "💟"
    )
    
    val colores = listOf(
        Color(0xFFFF0000), // Red
        Color(0xFFE91E63), // Pink
        Color(0xFF9C27B0), // Purple
        Color(0xFF673AB7), // Deep Purple
        Color(0xFF3F51B5), // Indigo
        Color(0xFF2196F3), // Blue
        Color(0xFF00BCD4), // Cyan
        Color(0xFF009688), // Teal
        Color(0xFF4CAF50), // Green
        Color(0xFF8BC34A), // Light Green
        Color(0xFFCDDC39), // Lime
        Color(0xFFFFEB3B), // Yellow
        Color(0xFFFFC107), // Amber
        Color(0xFFFF9800), // Orange
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        Color(0xFF9E9E9E), // Gray
        Color(0xFF607D8B), // Blue Gray
        Color(0xFF000000), // Black
        Color(0xFFFFFFFF)  // White
    )
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Título
                Text(
                    text = if (categoria == null) "Nueva Categoría" else "Editar Categoría",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Campo de nombre
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de la categoría") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )
                
                // Opción para alternar entre emoticono e imagen personalizada
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tipo de icono:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !usarImagenPersonalizada,
                            onClick = { usarImagenPersonalizada = false }
                        )
                        Text("Emoticono", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        RadioButton(
                            selected = usarImagenPersonalizada,
                            onClick = { usarImagenPersonalizada = true }
                        )
                        Text("Imagen", fontSize = 14.sp)
                    }
                }
                
                // Selección de emoticono (solo si no se usa imagen personalizada)
                if (!usarImagenPersonalizada) {
                    Text(
                        text = "Selecciona un emoticono:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(10),
                    modifier = Modifier
                        .height(80.dp)
                        .padding(bottom = 12.dp)
                ) {
                    items(emoticonos) { emoticono ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .padding(2.dp)
                                .background(
                                    if (emoticonoSeleccionado == emoticono) 
                                        MaterialTheme.colorScheme.primaryContainer 
                                    else 
                                        Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(
                                    if (emoticonoSeleccionado == emoticono) 2.dp else 1.dp,
                                    if (emoticonoSeleccionado == emoticono) 
                                        MaterialTheme.colorScheme.primary 
                                    else 
                                        MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { emoticonoSeleccionado = emoticono },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = emoticono,
                                fontSize = 20.sp
                            )
                        }
                    }
                }
                }
                
                // Selección de color
                Text(
                    text = "Selecciona un color:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .height(100.dp)
                        .padding(bottom = 12.dp)
                ) {
                    items(colores) { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .padding(2.dp)
                                .background(
                                    color,
                                    RoundedCornerShape(16.dp)
                                )
                                .border(
                                    if (colorSeleccionado == color) 3.dp else 1.dp,
                                    if (colorSeleccionado == color) Color.White else Color.Transparent,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { colorSeleccionado = color }
                        )
                    }
                }
                
                // Campo de imagen personalizada (solo si se usa imagen personalizada)
                if (usarImagenPersonalizada) {
                    Text(
                        text = "Selecciona una imagen:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    
                    // Botones para seleccionar imagen
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Botón para galería
                        OutlinedButton(
                            onClick = { launcherGaleria.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Galería",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Galería")
                        }
                        
                        // Botón para cámara
                        OutlinedButton(
                            onClick = { /* TODO: Implementar cámara */ },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Cámara",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cámara")
                        }
                    }
                    
                    // Mostrar imagen seleccionada si existe
                    if (imagenPersonalizada.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = "Imagen seleccionada:",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Image(
                                    painter = rememberAsyncImagePainter(imagenPersonalizada),
                                    contentDescription = "Imagen personalizada",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Toca para cambiar la imagen",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    // Información sobre la selección de imagen
                    Text(
                        text = "Selecciona una imagen desde tu galería para personalizar la categoría",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                
                // Botones
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Cancelar")
                    }
                    
                    Button(
                        onClick = {
                            if (nombre.isNotBlank()) {
                                val nuevaCategoria = Categoria(
                                    id = categoria?.id ?: System.currentTimeMillis().toString(),
                                    nombre = nombre,
                                    color = colorSeleccionado,
                                    icono = "folder", // Icono por defecto
                                    emoticono = emoticonoSeleccionado,
                                    imagenUrl = null, // Ya no se usa
                                    imagenPersonalizada = if (imagenPersonalizada.isBlank()) null else imagenPersonalizada,
                                    usarImagenPersonalizada = usarImagenPersonalizada
                                )
                                onSave(nuevaCategoria)
                            }
                        },
                        enabled = nombre.isNotBlank()
                    ) {
                        Text(if (categoria == null) "Crear" else "Guardar")
                    }
                }
                
                // Botón prominente para finalizar creación (solo para nuevas categorías)
                if (categoria == null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (nombre.isNotBlank()) {
                                val nuevaCategoria = Categoria(
                                    id = System.currentTimeMillis().toString(),
                                    nombre = nombre,
                                    color = colorSeleccionado,
                                    icono = "folder",
                                    emoticono = emoticonoSeleccionado,
                                    imagenUrl = null,
                                    imagenPersonalizada = if (imagenPersonalizada.isBlank()) null else imagenPersonalizada,
                                    usarImagenPersonalizada = usarImagenPersonalizada
                                )
                                onSave(nuevaCategoria)
                            }
                        },
                        enabled = nombre.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = "✅ FINALIZAR CREACIÓN",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        
    }
}
