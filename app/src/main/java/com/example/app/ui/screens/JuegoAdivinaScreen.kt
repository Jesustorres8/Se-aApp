package com.example.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

// Datos de ejemplo: lista de preguntas (puedes cargar de tu repositorio real)
data class AdivinaPregunta(val seña: String, val opciones: List<String>, val respuesta: String)

// Más emojis de señas para más preguntas
val preguntasBase = listOf(
    "👋" to "Hola",
    "👨‍👩‍👧‍👦" to "Familia",
    "🥗" to "Comida",
    "🎨" to "Colores",
    "🐶" to "Perro",
    "🐱" to "Gato",
    "🏫" to "Escuela",
    "🏠" to "Casa",
    "📚" to "Libro",
    "🚗" to "Carro",
    "🚲" to "Bicicleta",
    "💧" to "Agua",
    "🍎" to "Manzana",
    "🦻" to "Escuchar",
    "🙏" to "Gracias",
    "👂" to "Oído"
)

@Composable
fun JuegoAdivinaScreen(onBackClick: () -> Unit) {
    // Generar preguntas mezcladas
    val preguntas = remember {
        preguntasBase.shuffled().map { (emoji, palabra) ->
            val opciones = (preguntasBase.map { it.second } - palabra).shuffled().take(3) + palabra
            AdivinaPregunta(emoji, opciones.shuffled(), palabra)
        }
    }
    var idx by remember { mutableStateOf(0) }
    var aciertos by remember { mutableStateOf(0) }
    var terminado by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    var triggerNext by remember { mutableStateOf(false) }

    fun reiniciarJuego() {
        idx = 0
        aciertos = 0
        terminado = false
        feedback = ""
        triggerNext = false
    }

    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBackClick) { Text("Volver") }
            Spacer(Modifier.width(16.dp))
            Text("Aciertos: $aciertos", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
        Text("Adivina la Seña", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (!terminado) {
            Text("¿Qué significa esta seña?", fontSize = 18.sp)
            Spacer(Modifier.height(16.dp))
            Text(preguntas[idx].seña, fontSize = 48.sp, color = Color(0xFF1A237E))
            Spacer(Modifier.height(16.dp))
            preguntas[idx].opciones.shuffled().forEach { opcion ->
                Button(
                    onClick = {
                        if (opcion == preguntas[idx].respuesta) {
                            aciertos++
                            feedback = "¡Correcto!"
                        } else {
                            feedback = "Incorrecto"
                        }
                        if (idx < preguntas.size - 1) {
                            triggerNext = true
                        } else {
                            terminado = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (opcion == preguntas[idx].respuesta) Color(0xFFC8E6C9) else Color(0xFFFFF59D)
                    )
                ) {
                    Text(opcion, fontSize = 18.sp, color = Color(0xFF1A237E))
                }
            }
            Spacer(Modifier.height(16.dp))
            if (feedback.isNotEmpty()) {
                Text(feedback, color = if (feedback == "¡Correcto!") Color(0xFF388E3C) else Color(0xFFD32F2F))
            }
        } else {
            Text("Juego terminado. Aciertos: $aciertos/${preguntas.size}", color = Color(0xFF388E3C), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { reiniciarJuego() }) {
                Text("Jugar de nuevo")
            }
        }
    }
    LaunchedEffect(triggerNext) {
        if (triggerNext) {
            kotlinx.coroutines.delay(800)
            idx++
            feedback = ""
            triggerNext = false
        }
    }
} 