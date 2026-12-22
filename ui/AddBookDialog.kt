package com.example.minilibrary.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.minilibrary.data.BookStatus
import com.example.minilibrary.data.Shelf
import java.io.File

private enum class PhotoTarget { FRONT, BACK, SPINE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookDialog(
    shelves: List<Shelf>,
    onDismiss: () -> Unit,
    onAdd: (shelfId: Long, title: String, author: String, comment: String,
            status: BookStatus, front: String?, back: String?, spine: String?) -> Unit
) {
    val context = LocalContext.current
    var shelfId by remember { mutableStateOf(shelves.firstOrNull()?.id ?: 0L) }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(BookStatus.WANT_TO_READ) }
    var front by remember { mutableStateOf<String?>(null) }
    var back by remember { mutableStateOf<String?>(null) }
    var spine by remember { mutableStateOf<String?>(null) }
    var shelfPicker by remember { mutableStateOf(false) }
    var pendingFile by remember { mutableStateOf<File?>(null) }
    var pendingTarget by remember { mutableStateOf<PhotoTarget?>(null) }

    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            val path = pendingFile?.absolutePath
            if (path != null) {
                when (pendingTarget) {
                    PhotoTarget.FRONT -> front = path
                    PhotoTarget.BACK -> back = path
                    PhotoTarget.SPINE -> spine = path
                    null -> {}
                }
            }
        }
        pendingFile = null
        pendingTarget = null
    }

    fun capture(target: PhotoTarget) {
        val file = createPhotoFile(context)
        val uri: Uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file
        )
        pendingFile = file
        pendingTarget = target
        takePicture.launch(uri)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая книга") },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PhotoSlot("Корешок", spine, Modifier.weight(1f)) { capture(PhotoTarget.SPINE) }
                    PhotoSlot("Спереди", front, Modifier.weight(1f)) { capture(PhotoTarget.FRONT) }
                    PhotoSlot("Сзади", back, Modifier.weight(1f)) { capture(PhotoTarget.BACK) }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Автор") },
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    OutlinedButton(
                        onClick = { shelfPicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Полка: ${shelves.find { it.id == shelfId }?.name ?: "—"}")
                    }
                    DropdownMenu(shelfPicker, { shelfPicker = false }) {
                        shelves.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s.name) },
                                onClick = { shelfId = s.id; shelfPicker = false }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BookStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(statusLabel(st)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(shelfId, title.trim(), author.trim(), "", status, front, back, spine)
                },
                enabled = title.isNotBlank() && shelfId != 0L
            ) { Text("Добавить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun PhotoSlot(
    label: String,
    photoPath: String?,
    modifier: Modifier = Modifier,
    onTakePhoto: () -> Unit
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onTakePhoto() },
            contentAlignment = Alignment.Center
        ) {
            if (photoPath != null) {
                AsyncImage(
                    model = File(photoPath),
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(Icons.Default.PhotoCamera, contentDescription = "Снять $label")
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
