package com.example.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

// Datos de ejemplo: pares de palabra y seña (puedes cambiar por videos o imágenes reales)
data class MemoramaCard(val id: Int, val contenido: String, val esSeña: Boolean)

@Composable
fun JuegoMemoramaScreen(onBackClick: () -> Unit) {
    // Más pares de emojis para llenar la pantalla
    val pares = listOf(
        "👋", "👨‍👩‍👧‍👦", "🥗", "🎨", "🐶", "🐱", "🏫", "🏠", "📚", "🚗", "🚲", "💧", "🍎", "🦻", "🙏", "👂"
    )
    // Generar cartas mezcladas (cada emoji aparece dos veces)
    val cartas = remember { (pares + pares).shuffled(Random(System.currentTimeMillis())) }
    var seleccionadas by remember { mutableStateOf(listOf<Int>()) }
    var encontradas by remember { mutableStateOf(setOf<Int>()) }
    var intentos by remember { mutableStateOf(0) }
    var mensaje by remember { mutableStateOf("") }
    var triggerReset by remember { mutableStateOf(false) }
    var juegoTerminado by remember { mutableStateOf(false) }

    fun reiniciarJuego() {
        seleccionadas = listOf()
        encontradas = setOf()
        intentos = 0
        mensaje = ""
        triggerReset = false
        juegoTerminado = false
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBackClick) { Text("Volver") }
            Spacer(Modifier.width(16.dp))
            Text("Intentos: $intentos", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
        Text("Memorama de Señas", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Empareja las señas iguales.")
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(cartas.size) { idx ->
                val volteada = idx in seleccionadas || idx in encontradas
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .background(
                            color = when {
                                idx in encontradas -> Color(0xFFC8E6C9)
                                volteada -> Color(0xFFE3F2FD)
                                else -> Color(0xFF90CAF9)
                            },
                            shape = MaterialTheme.shapes.medium
                        )
                        .clickable(enabled = !volteada && seleccionadas.size < 2 && !juegoTerminado) {
                            seleccionadas = seleccionadas + idx
                            if (seleccionadas.size == 2) {
                                intentos++
                                val c1 = cartas[seleccionadas[0]]
                                val c2 = cartas[seleccionadas[1]]
                                if (c1 == c2) {
                                    encontradas = encontradas + seleccionadas[0] + seleccionadas[1]
                                    mensaje = "¡Correcto!"
                                    if (encontradas.size + 2 == cartas.size) {
                                        juegoTerminado = true
                                    }
                                } else {
                                    mensaje = "Intenta de nuevo"
                                }
                                triggerReset = true
                            }
                        }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (volteada) {
                        Text(
                            cartas[idx],
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (cartas[idx] in listOf("👋", "👨‍👩‍👧‍👦", "🥗", "🎨", "🐶", "🐱", "🏫", "🏠", "📚", "🚗", "🚲", "💧", "🍎", "🦻", "🙏", "👂")) Color(0xFF1A237E) else Color(0xFF388E3C)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (juegoTerminado) {
            Text("¡Felicidades! Has encontrado todos los pares.", color = Color(0xFF388E3C), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { reiniciarJuego() }) {
                Text("Jugar de nuevo")
            }
        } else if (mensaje.isNotEmpty()) {
            Text(mensaje, color = if (mensaje == "¡Correcto!") Color(0xFF388E3C) else Color(0xFFD32F2F))
        }
    }
    LaunchedEffect(triggerReset) {
        if (triggerReset) {
            kotlinx.coroutines.delay(800)
            seleccionadas = listOf()
            mensaje = ""
            triggerReset = false
        }
    }
} 