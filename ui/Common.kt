package com.example.minilibrary.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import com.example.minilibrary.data.BookStatus
import java.io.File
import kotlin.math.absoluteValue

fun createPhotoFile(context: Context): File {
    val dir = File(context.filesDir, "photos").apply { mkdirs() }
    return File(dir, "IMG_${System.currentTimeMillis()}.jpg")
}

fun statusLabel(status: BookStatus): String = when (status) {
    BookStatus.WANT_TO_READ -> "Хочу"
    BookStatus.READING -> "Читаю"
    BookStatus.READ -> "Прочитано"
}

fun bookColor(id: Long): Color {
    val colors = listOf(
        Color(0xFFEF5350), Color(0xFFAB47BC), Color(0xFF5C6BC0),
        Color(0xFF29B6F6), Color(0xFF26A69A), Color(0xFF66BB6A),
        Color(0xFFFFCA28), Color(0xFFFF7043), Color(0xFF8D6E63)
    )
    return colors[(id.toInt().absoluteValue) % colors.size]
}

@Composable
fun PhotoOrFallback(
    path: String?,
    label: String,
    fallbackColor: Color,
    modifier: Modifier = Modifier
) {
    if (path != null) {
        AsyncImage(
            model = File(path),
            contentDescription = label,
            modifier = modifier.fillMaxSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )
    } else {
        Box(
            modifier.fillMaxSize().background(fallbackColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label.take(2).uppercase(),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
