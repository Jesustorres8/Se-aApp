package com.example.app.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.app.data.VideoCloudinary
import com.example.app.data.videosCloudinary

@Composable
fun VideosCloudinaryScreen() {
    val context = LocalContext.current
    var videoSeleccionado by remember { mutableStateOf<VideoCloudinary?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Videos de Cloudinary", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(videosCloudinary) { video ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { videoSeleccionado = video }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = video.titulo, style = MaterialTheme.typography.titleMedium)
                        Text(text = video.descripcion, style = MaterialTheme.typography.bodySmall)
                        Text(text = video.url, maxLines = 1, style = MaterialTheme.typography.bodySmall)
                        Text(text = "Toca para ver el video", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Preview del video seleccionado
        videoSeleccionado?.let { video ->
            Spacer(modifier = Modifier.height(16.dp))
            Text("Preview: ${video.titulo}", style = MaterialTheme.typography.titleMedium)
            AndroidView(
                factory = {
                    VideoView(context).apply {
                        setVideoURI(Uri.parse(video.url))
                        setMediaController(MediaController(context).apply {
                            setAnchorView(this@apply)
                        })
                        setOnPreparedListener { start() }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }
    }
} 