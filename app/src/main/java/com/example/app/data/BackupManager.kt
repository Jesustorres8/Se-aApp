package com.example.app.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class BackupManager(private val context: Context) {
    
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("SeñasAppBackup", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val KEY_LAST_BACKUP = "last_backup_date"
        private const val KEY_BACKUP_COUNT = "backup_count"
        private const val BACKUP_FOLDER = "SeñasApp_Backups"
    }
    
    // Crear copia de seguridad completa
    fun crearBackup(): BackupResult {
        return try {
            val backupData = BackupData(
                fecha = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date()),
                version = "1.0.0",
                categorias = Repositorio.categorias,
                videos = Repositorio.videos,
                configuracion = obtenerConfiguracionActual()
            )
            
            val backupJson = gson.toJson(backupData)
            val backupFile = crearArchivoBackup(backupData.fecha)
            
            FileWriter(backupFile).use { writer ->
                writer.write(backupJson)
            }
            
            // Actualizar estadísticas de backup
            actualizarEstadisticasBackup()
            
            BackupResult(
                exitoso = true,
                mensaje = "Backup creado exitosamente: ${backupFile.name}",
                archivo = backupFile.absolutePath
            )
        } catch (e: Exception) {
            BackupResult(
                exitoso = false,
                mensaje = "Error al crear backup: ${e.message}",
                archivo = null
            )
        }
    }
    
    // Restaurar copia de seguridad
    fun restaurarBackup(archivoBackup: File): BackupResult {
        return try {
            val backupJson = archivoBackup.readText()
            val backupData = gson.fromJson(backupJson, BackupData::class.java)
            
            // Restaurar datos
            Repositorio.categorias.clear()
            Repositorio.categorias.addAll(backupData.categorias)
            
            Repositorio.videos.clear()
            Repositorio.videos.addAll(backupData.videos)
            
            // Restaurar configuración
            restaurarConfiguracion(backupData.configuracion)
            
            BackupResult(
                exitoso = true,
                mensaje = "Backup restaurado exitosamente desde: ${archivoBackup.name}",
                archivo = archivoBackup.absolutePath
            )
        } catch (e: Exception) {
            BackupResult(
                exitoso = false,
                mensaje = "Error al restaurar backup: ${e.message}",
                archivo = null
            )
        }
    }
    
    // Obtener lista de backups disponibles
    fun obtenerBackupsDisponibles(): List<BackupInfo> {
        val backupFolder = File(context.getExternalFilesDir(null), BACKUP_FOLDER)
        if (!backupFolder.exists()) return emptyList()
        
        return backupFolder.listFiles()
            ?.filter { it.extension == "json" }
            ?.map { file ->
                BackupInfo(
                    nombre = file.name,
                    ruta = file.absolutePath,
                    fecha = obtenerFechaArchivo(file),
                    tamano = file.length()
                )
            }
            ?.sortedByDescending { it.fecha }
            ?: emptyList()
    }
    
    // Crear archivo de backup
    private fun crearArchivoBackup(fecha: String): File {
        val backupFolder = File(context.getExternalFilesDir(null), BACKUP_FOLDER)
        if (!backupFolder.exists()) {
            backupFolder.mkdirs()
        }
        
        return File(backupFolder, "backup_$fecha.json")
    }
    
    // Obtener configuración actual
    private fun obtenerConfiguracionActual(): Map<String, Any> {
        return mapOf(
            "tema_oscuro" to sharedPreferences.getBoolean("tema_oscuro", false),
            "tamano_fuente" to sharedPreferences.getInt("tamano_fuente", 16),
            "ordenamiento_default" to (sharedPreferences.getString("ordenamiento_default", "ALFABETICO") ?: "ALFABETICO"),
            "mostrar_favoritos_primero" to sharedPreferences.getBoolean("mostrar_favoritos_primero", false),
            "auto_play_videos" to sharedPreferences.getBoolean("auto_play_videos", false)
        )
    }
    
    // Restaurar configuración
    private fun restaurarConfiguracion(configuracion: Map<String, Any>) {
        sharedPreferences.edit().apply {
            configuracion.forEach { (key, value) ->
                when (value) {
                    is Boolean -> putBoolean(key, value)
                    is Int -> putInt(key, value)
                    is String -> putString(key, value)
                }
            }
        }.apply()
    }
    
    // Actualizar estadísticas de backup
    private fun actualizarEstadisticasBackup() {
        val fechaActual = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val backupCount = sharedPreferences.getInt(KEY_BACKUP_COUNT, 0) + 1
        
        sharedPreferences.edit()
            .putString(KEY_LAST_BACKUP, fechaActual)
            .putInt(KEY_BACKUP_COUNT, backupCount)
            .apply()
    }
    
    // Obtener fecha del archivo
    private fun obtenerFechaArchivo(archivo: File): String {
        return try {
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(archivo.lastModified()))
        } catch (e: Exception) {
            "Fecha desconocida"
        }
    }
    
    // Obtener información del último backup
    fun obtenerInfoUltimoBackup(): BackupInfo? {
        val ultimaFecha = sharedPreferences.getString(KEY_LAST_BACKUP, null)
        val backupCount = sharedPreferences.getInt(KEY_BACKUP_COUNT, 0)
        
        if (ultimaFecha == null) return null
        
        return BackupInfo(
            nombre = "Último backup",
            ruta = "N/A",
            fecha = ultimaFecha,
            tamano = backupCount.toLong()
        )
    }
    
    // Eliminar backup
    fun eliminarBackup(archivoBackup: File): Boolean {
        return try {
            archivoBackup.delete()
        } catch (e: Exception) {
            false
        }
    }
}

// Clases de datos para el backup
data class BackupData(
    val fecha: String,
    val version: String,
    val categorias: List<Categoria>,
    val videos: List<Video>,
    val configuracion: Map<String, Any>
)

data class BackupResult(
    val exitoso: Boolean,
    val mensaje: String,
    val archivo: String?
)

data class BackupInfo(
    val nombre: String,
    val ruta: String,
    val fecha: String,
    val tamano: Long
)
