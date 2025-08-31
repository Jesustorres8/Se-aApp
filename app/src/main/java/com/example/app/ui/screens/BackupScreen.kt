package com.example.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RestorePage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app.data.BackupManager
import com.example.app.data.BackupInfo
import java.io.File
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val backupManager = remember { BackupManager(context) }
    
    var backups by remember { mutableStateOf<List<BackupInfo>>(emptyList()) }
    var infoUltimoBackup by remember { mutableStateOf<BackupInfo?>(null) }
    var mostrarDialogoRestaurar by remember { mutableStateOf<BackupInfo?>(null) }
    var mostrarDialogoEliminar by remember { mutableStateOf<BackupInfo?>(null) }
    var mensajeBackup by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    
    // Cargar backups al iniciar
    LaunchedEffect(Unit) {
        cargarBackups(backupManager) { listaBackups, ultimoBackup ->
            backups = listaBackups
            infoUltimoBackup = ultimoBackup
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Copia de Seguridad",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Información del último backup
                infoUltimoBackup?.let { ultimoBackup ->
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
                                text = "📊 Información de Backup",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Último backup: ${ultimoBackup.fecha}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Total de backups: ${ultimoBackup.tamano}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Botón para crear nuevo backup
                Button(
                    onClick = {
                        isLoading = true
                        crearNuevoBackup(backupManager) { resultado ->
                            mensajeBackup = resultado.mensaje
                            isLoading = false
                            // Recargar backups
                            cargarBackups(backupManager) { listaBackups, ultimoBackup ->
                                backups = listaBackups
                                infoUltimoBackup = ultimoBackup
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    Icon(
                        imageVector = Icons.Default.Backup,
                        contentDescription = "Crear Backup",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isLoading) "Creando backup..." else "🔄 Crear Nuevo Backup",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "📁 Backups Disponibles",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (backups.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Backup,
                                contentDescription = "Sin backups",
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No hay backups disponibles",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Crea tu primer backup para proteger tu configuración",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            } else {
                items(backups) { backup ->
                    BackupCard(
                        backup = backup,
                        onRestoreClick = { mostrarDialogoRestaurar = backup },
                        onDeleteClick = { mostrarDialogoEliminar = backup }
                    )
                }
            }
        }
        
        // Mostrar mensaje de backup
        mensajeBackup?.let { mensaje ->
            LaunchedEffect(mensaje) {
                kotlinx.coroutines.delay(3000)
                mensajeBackup = null
            }
            
            Snackbar(
                modifier = Modifier.padding(16.dp),
                action = {
                    TextButton(onClick = { mensajeBackup = null }) {
                        Text("Cerrar")
                    }
                }
            ) {
                Text(mensaje)
            }
        }
        
        // Diálogo de confirmación para restaurar
        mostrarDialogoRestaurar?.let { backup ->
            AlertDialog(
                onDismissRequest = { mostrarDialogoRestaurar = null },
                title = { Text("Restaurar Backup") },
                text = { 
                    Text(
                        "¿Estás seguro de que quieres restaurar el backup '${backup.nombre}'? " +
                        "Esta acción sobrescribirá todos los datos actuales."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            restaurarBackup(backupManager, backup) { resultado ->
                                mensajeBackup = resultado.mensaje
                                mostrarDialogoRestaurar = null
                                // Recargar backups
                                cargarBackups(backupManager) { listaBackups, ultimoBackup ->
                                    backups = listaBackups
                                    infoUltimoBackup = ultimoBackup
                                }
                            }
                        }
                    ) {
                        Text("Restaurar", color = MaterialTheme.colorScheme.primary)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { mostrarDialogoRestaurar = null }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
        
        // Diálogo de confirmación para eliminar
        mostrarDialogoEliminar?.let { backup ->
            AlertDialog(
                onDismissRequest = { mostrarDialogoEliminar = null },
                title = { Text("Eliminar Backup") },
                text = { 
                    Text(
                        "¿Estás seguro de que quieres eliminar el backup '${backup.nombre}'? " +
                        "Esta acción no se puede deshacer."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            eliminarBackup(backupManager, backup) { exitoso ->
                                if (exitoso) {
                                    mensajeBackup = "Backup eliminado exitosamente"
                                    // Recargar backups
                                    cargarBackups(backupManager) { listaBackups, ultimoBackup ->
                                        backups = listaBackups
                                        infoUltimoBackup = ultimoBackup
                                    }
                                } else {
                                    mensajeBackup = "Error al eliminar el backup"
                                }
                                mostrarDialogoEliminar = null
                            }
                        }
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { mostrarDialogoEliminar = null }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun BackupCard(
    backup: BackupInfo,
    onRestoreClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = backup.nombre,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Fecha: ${backup.fecha}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tamaño: ${formatearTamano(backup.tamano)}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onRestoreClick) {
                        Icon(
                            imageVector = Icons.Default.RestorePage,
                            contentDescription = "Restaurar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

// Funciones auxiliares
private fun cargarBackups(
    backupManager: BackupManager,
    onBackupsLoaded: (List<BackupInfo>, BackupInfo?) -> Unit
) {
    val backups = backupManager.obtenerBackupsDisponibles()
    val ultimoBackup = backupManager.obtenerInfoUltimoBackup()
    onBackupsLoaded(backups, ultimoBackup)
}

private fun crearNuevoBackup(
    backupManager: BackupManager,
    onBackupCompletado: (com.example.app.data.BackupResult) -> Unit
) {
    val resultado = backupManager.crearBackup()
    onBackupCompletado(resultado)
}

private fun restaurarBackup(
    backupManager: BackupManager,
    backup: BackupInfo,
    onRestoreCompletado: (com.example.app.data.BackupResult) -> Unit
) {
    val archivo = File(backup.ruta)
    val resultado = backupManager.restaurarBackup(archivo)
    onRestoreCompletado(resultado)
}

private fun eliminarBackup(
    backupManager: BackupManager,
    backup: BackupInfo,
    onDeleteCompletado: (Boolean) -> Unit
) {
    val archivo = File(backup.ruta)
    val exitoso = backupManager.eliminarBackup(archivo)
    onDeleteCompletado(exitoso)
}

private fun formatearTamano(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
        else -> "${bytes / (1024 * 1024 * 1024)} GB"
    }
}
