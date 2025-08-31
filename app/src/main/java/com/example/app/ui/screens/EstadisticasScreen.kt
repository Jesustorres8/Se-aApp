package com.example.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app.data.Repositorio
import com.example.app.data.Categoria
import com.example.app.data.Video

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadisticasScreen(
    onBackClick: () -> Unit
) {
    val categorias = Repositorio.obtenerCategoriasOrdenadas()
    val totalVideos = Repositorio.videos.size
    val videosFavoritos = Repositorio.obtenerVideosFavoritos().size
    val videosVistos = Repositorio.videos.count { it.esFavorito } // Por ahora usamos favoritos como "vistos"
    
    val progresoGeneral = if (totalVideos > 0) (videosVistos.toFloat() / totalVideos.toFloat()) * 100 else 0f
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Estadísticas y Progreso",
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
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Resumen general
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "📊 Resumen General",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatCard(
                                icon = Icons.Default.VideoLibrary,
                                title = "Total Videos",
                                value = totalVideos.toString(),
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatCard(
                                icon = Icons.Default.Star,
                                title = "Favoritos",
                                value = videosFavoritos.toString(),
                                color = Color(0xFFFFD700)
                            )
                            StatCard(
                                icon = Icons.Default.PlayCircle,
                                title = "Vistos",
                                value = videosVistos.toString(),
                                color = Color(0xFF4CAF50)
                            )
                        }
                    }
                }
            }
            
            // Barra de progreso general
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "🎯 Progreso General",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        LinearProgressIndicator(
                            progress = progresoGeneral / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "${String.format("%.1f", progresoGeneral)}% completado",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Estadísticas por categoría
            item {
                Text(
                    text = "📁 Progreso por Categoría",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            items(categorias) { categoria ->
                if (categoria.id != "14") { // Excluir "Mis Videos"
                    CategoriaProgressCard(categoria = categoria)
                }
            }
            
            // Información adicional
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "ℹ️ Información de la App",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        InfoRow(
                            icon = Icons.Default.Category,
                            text = "Categorías disponibles: ${categorias.size}"
                        )
                        InfoRow(
                            icon = Icons.Default.VideoLibrary,
                            text = "Videos en la biblioteca: $totalVideos"
                        )
                        InfoRow(
                            icon = Icons.Default.Star,
                            text = "Sistema de favoritos activo"
                        )
                        InfoRow(
                            icon = Icons.Default.Games,
                            text = "Juegos educativos disponibles"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = color,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = title,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CategoriaProgressCard(categoria: Categoria) {
    val videosEnCategoria = Repositorio.obtenerVideosPorCategoria(categoria.id).size
    val videosVistosEnCategoria = Repositorio.obtenerVideosPorCategoria(categoria.id).count { it.esFavorito }
    val progresoCategoria = if (videosEnCategoria > 0) (videosVistosEnCategoria.toFloat() / videosEnCategoria.toFloat()) * 100 else 0f
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono/emoticono de la categoría
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = categoria.color.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (categoria.usarImagenPersonalizada && categoria.imagenPersonalizada != null) {
                    Text(
                        text = "🖼️",
                        fontSize = 20.sp
                    )
                } else {
                    Text(
                        text = categoria.emoticono,
                        fontSize = 20.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Información de la categoría
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = categoria.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$videosVistosEnCategoria de $videosEnCategoria videos",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                LinearProgressIndicator(
                    progress = progresoCategoria / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = categoria.color,
                    trackColor = categoria.color.copy(alpha = 0.2f)
                )
                
                Text(
                    text = "${String.format("%.0f", progresoCategoria)}%",
                    fontSize = 12.sp,
                    color = categoria.color,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}
