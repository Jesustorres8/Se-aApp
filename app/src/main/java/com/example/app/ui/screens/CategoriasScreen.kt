package com.example.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import com.example.app.data.Repositorio
import com.example.app.ui.components.CategoriaCard
import com.example.app.ui.components.CategoriaDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasScreen(
    onCategoriaClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var categorias = Repositorio.obtenerCategoriasOrdenadas()
    var mostrarDialogoCrearCategoria by remember { mutableStateOf(false) }
    var categoriaParaEditar by remember { mutableStateOf<com.example.app.data.Categoria?>(null) }
    var categoriaSeleccionadaParaEliminar by remember { mutableStateOf<String?>(null) }
    var queryBusqueda by remember { mutableStateOf("") }
    
    // Filtrar categorías según la búsqueda
    val categoriasFiltradas = remember(queryBusqueda) {
        if (queryBusqueda.isEmpty()) {
            categorias
        } else {
            categorias.filter { 
                it.nombre.contains(queryBusqueda, ignoreCase = true) ||
                it.emoticono.contains(queryBusqueda, ignoreCase = true)
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Categorías",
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
                    // Botón + para crear nueva categoría (movido hacia arriba)
                    IconButton(
                        onClick = { mostrarDialogoCrearCategoria = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Crear nueva categoría",
                            tint = MaterialTheme.colorScheme.onSurface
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
                .padding(horizontal = 16.dp)
        ) {
            // Barra de búsqueda
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = queryBusqueda,
                onValueChange = { queryBusqueda = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("🔍 Buscar categorías...") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (categoriasFiltradas.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "📁",
                                    fontSize = 48.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (queryBusqueda.isEmpty()) {
                                        "No hay categorías creadas"
                                    } else {
                                        "No se encontraron categorías"
                                    },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (queryBusqueda.isEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Toca el botón + para crear tu primera categoría",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(categoriasFiltradas) { index, categoria ->
                        val videoCount = Repositorio.obtenerVideosPorCategoria(categoria.id).size
                        CategoriaCard(
                            categoria = categoria,
                            videoCount = videoCount,
                            onClick = { onCategoriaClick(categoria.id) },
                            onDeleteClick = { 
                                if (categoria.id != "14") { // No permitir eliminar "Mis Videos"
                                    categoriaSeleccionadaParaEliminar = categoria.id
                                }
                            },
                            onEditClick = {
                                if (categoria.id != "14") { // No permitir editar "Mis Videos"
                                    categoriaParaEditar = categoria
                                }
                            },
                            index = index
                        )
                    }
                }
            }
        }
        
        // Diálogo para crear nueva categoría
        if (mostrarDialogoCrearCategoria) {
            CategoriaDialog(
                categoria = null,
                onDismiss = { mostrarDialogoCrearCategoria = false },
                onSave = { nuevaCategoria ->
                    Repositorio.crearNuevaCategoria(
                        nuevaCategoria.nombre,
                        nuevaCategoria.color,
                        nuevaCategoria.icono,
                        nuevaCategoria.emoticono,
                        nuevaCategoria.imagenUrl,
                        nuevaCategoria.imagenPersonalizada,
                        nuevaCategoria.usarImagenPersonalizada
                    )
                    mostrarDialogoCrearCategoria = false
                }
            )
        }
        
        // Diálogo para editar categoría
        if (categoriaParaEditar != null) {
            CategoriaDialog(
                categoria = categoriaParaEditar,
                onDismiss = { categoriaParaEditar = null },
                onSave = { categoriaEditada ->
                    Repositorio.editarCategoria(
                        categoriaEditada.id,
                        categoriaEditada.nombre,
                        categoriaEditada.color,
                        categoriaEditada.emoticono,
                        categoriaEditada.imagenUrl,
                        categoriaEditada.imagenPersonalizada,
                        categoriaEditada.usarImagenPersonalizada
                    )
                    categoriaParaEditar = null
                }
            )
        }
        
        // Diálogo de confirmación para eliminar categoría
        if (categoriaSeleccionadaParaEliminar != null) {
            val categoria = categorias.find { it.id == categoriaSeleccionadaParaEliminar }
            AlertDialog(
                onDismissRequest = { categoriaSeleccionadaParaEliminar = null },
                title = { Text("Eliminar Categoría") },
                text = { 
                    Text(
                        "¿Estás seguro de que quieres eliminar la categoría '${categoria?.nombre}'? " +
                        "Todos los videos de esta categoría se moverán a 'Mis Videos'."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            categoriaSeleccionadaParaEliminar?.let { categoriaId ->
                                Repositorio.eliminarCategoria(categoriaId)
                            }
                            categoriaSeleccionadaParaEliminar = null
                        }
                    ) {
                        Text("Eliminar", color = Color.Red)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { categoriaSeleccionadaParaEliminar = null }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}