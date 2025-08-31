package com.example.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app.data.Ordenamiento
import com.example.app.data.Repositorio
import com.example.app.ui.components.VideoCard
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.app.R
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    onVideoClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onCategoriasClick: () -> Unit,
    onSubirVideoClick: () -> Unit,
    onGestionarVideosClick: () -> Unit,
    onJuegosClick: () -> Unit,
    onBackupClick: () -> Unit,
    onConfiguracionRotacionClick: () -> Unit
) {
    var ordenamiento by remember { mutableStateOf(Ordenamiento.ALFABETICO) }
    var mostrarMenuOrdenamiento by remember { mutableStateOf(false) }
    
    val videos = remember(ordenamiento) {
        Repositorio.obtenerVideosOrdenados(ordenamiento)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Señapp",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    // Botón de búsqueda
                    IconButton(onClick = onSearchClick) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar"
                        )
                    }
                    
                    // Botón de ordenamiento
                    IconButton(onClick = { mostrarMenuOrdenamiento = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Ordenar"
                        )
                    }
                    
                    DropdownMenu(
                        expanded = mostrarMenuOrdenamiento,
                        onDismissRequest = { mostrarMenuOrdenamiento = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Alfabético") },
                            onClick = {
                                ordenamiento = Ordenamiento.ALFABETICO
                                mostrarMenuOrdenamiento = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Fecha") },
                            onClick = {
                                ordenamiento = Ordenamiento.FECHA
                                mostrarMenuOrdenamiento = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Duración") },
                            onClick = {
                                ordenamiento = Ordenamiento.DURACION
                                mostrarMenuOrdenamiento = false
                            }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                // Centrar el círculo con LSC en toda la pantalla
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surface,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "LSC",
                            fontSize = 56.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "LENGUA DE SEÑAS\nCOLOMBIANA",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                // Botón de categorías
                Button(
                    onClick = onCategoriasClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "Ver por Categorías",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Botón de lista de mis videos (todos)
                Button(
                    onClick = { 
                        onVideoClick("lista_mis_videos")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary
                    )
                ) {
                    Text(
                        text = "📁 Lista de Mis Videos",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Botón de mis videos (solo favoritos)
                Button(
                    onClick = { 
                        onVideoClick("mis_videos_favoritos")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800)
                    )
                ) {
                    Text(
                        text = "⭐ Mis Videos Favoritos",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                
                // Botón de Estadísticas y Progreso
                Button(
                    onClick = { 
                        onVideoClick("estadisticas")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text(
                        text = "📊 Estadísticas y Progreso",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Botón único de Juegos
                Button(
                    onClick = onJuegosClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB39DDB)
                    )
                ) {
                    Text(
                        text = "🎮 Juegos",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                
                // Botón de Copia de Seguridad
                Button(
                    onClick = onBackupClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF795548)
                    )
                ) {
                    Text(
                        text = "💾 Copia de Seguridad",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Ya no mostramos la lista de videos en la pantalla principal
            // Solo mostramos los botones principales
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
} 