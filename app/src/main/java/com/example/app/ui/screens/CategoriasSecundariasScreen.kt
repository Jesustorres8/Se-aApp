package com.example.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import com.example.app.data.Categoria
import com.example.app.data.Repositorio
import com.example.app.ui.components.CategoriaCard
import com.example.app.ui.components.CategoriaDialog

@Composable
fun CategoriasSecundariasScreen(
    categoriaPrincipal: Categoria,
    onCategoriaSecundariaClick: (String) -> Unit
) {
    var categoriasSecundarias = Repositorio.obtenerSubcategoriasOrdenadas(categoriaPrincipal.id)
    var categoriaParaEditar by remember { mutableStateOf<Categoria?>(null) }
    var categoriaSeleccionadaParaEliminar by remember { mutableStateOf<String?>(null) }
    var queryBusqueda by remember { mutableStateOf("") }
    
    // Filtrar categorías secundarias según la búsqueda
    val categoriasSecundariasFiltradas = remember(queryBusqueda) {
        if (queryBusqueda.isEmpty()) {
            categoriasSecundarias
        } else {
            categoriasSecundarias.filter { 
                it.nombre.contains(queryBusqueda, ignoreCase = true) ||
                it.emoticono.contains(queryBusqueda, ignoreCase = true)
            }
        }
    }
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Título de la categoría principal
            Text(
                text = "Categorías de: ${categoriaPrincipal.nombre}",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            // Barra de búsqueda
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
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (categoriasSecundariasFiltradas.isEmpty()) {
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
                                    text = "📂",
                                    fontSize = 48.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (queryBusqueda.isEmpty()) {
                                        "No hay categorías en ${categoriaPrincipal.nombre}"
                                    } else {
                                        "No se encontraron categorías"
                                    },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(categoriasSecundariasFiltradas) { index, categoriaSecundaria ->
                        val videoCount = Repositorio.obtenerVideosPorCategoria(categoriaSecundaria.id).size
                        CategoriaCard(
                            categoria = categoriaSecundaria,
                            videoCount = videoCount,
                            onClick = { onCategoriaSecundariaClick(categoriaSecundaria.id) },
                            onDeleteClick = { 
                                categoriaSeleccionadaParaEliminar = categoriaSecundaria.id
                            },
                            onEditClick = {
                                categoriaParaEditar = categoriaSecundaria
                            },
                            index = index
                        )
                    }
                }
            }
        }
        
        // Diálogo para editar categoría secundaria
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
        
        // Diálogo de confirmación para eliminar categoría secundaria
        if (categoriaSeleccionadaParaEliminar != null) {
            val categoriaSecundaria = categoriasSecundarias.find { it.id == categoriaSeleccionadaParaEliminar }
            AlertDialog(
                onDismissRequest = { categoriaSeleccionadaParaEliminar = null },
                title = { Text("Eliminar Categoría") },
                text = { 
                    Text(
                        "¿Estás seguro de que quieres eliminar la categoría '${categoriaSecundaria?.nombre}'? " +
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
