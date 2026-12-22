package com.example.minilibrary.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.minilibrary.data.Book
import com.example.minilibrary.data.BookStatus
import com.example.minilibrary.data.Shelf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailSheet(
    book: Book,
    allShelves: List<Shelf>,
    onDismiss: () -> Unit,
    onUpdate: (Book) -> Unit,
    onDelete: () -> Unit,
    onMoveToShelf: (Long) -> Unit
) {
    var editedComment by remember { mutableStateOf(book.comment) }
    var editedStatus by remember { mutableStateOf(book.status) }
    var flipped by remember { mutableStateOf(false) }
    val angle by animateFloatAsState(if (flipped) 180f else 0f, label = "flip")
    var showShelfPicker by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(width = 180.dp, height = 260.dp)
                    .clickable { flipped = !flipped }
                    .graphicsLayer {
                        rotationY = angle
                        cameraDistance = 12f * density
                    },
                contentAlignment = Alignment.Center
            ) {
                if (angle <= 90f) {
                    PhotoOrFallback(
                        path = book.spinePhoto,
                        label = book.title,
                        fallbackColor = bookColor(book.id)
                    )
                } else {
                    Box(Modifier.graphicsLayer { rotationY = 180f }) {
                        PhotoOrFallback(
                            path = book.frontPhoto,
                            label = book.title,
                            fallbackColor = bookColor(book.id)
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Нажмите, чтобы перевернуть",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))
            Text(book.title, style = MaterialTheme.typography.titleLarge)
            if (book.author.isNotBlank()) {
                Text(
                    book.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BookStatus.entries.forEach { st ->
                    FilterChip(
                        selected = editedStatus == st,
                        onClick = { editedStatus = st },
                        label = { Text(statusLabel(st)) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = editedComment,
                onValueChange = { editedComment = it },
                label = { Text("Мой комментарий") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showShelfPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Переместить на другую полку") }
                DropdownMenu(
                    expanded = showShelfPicker,
                    onDismissRequest = { showShelfPicker = false }
                ) {
                    allShelves.filter { it.id != book.shelfId }.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.name) },
                            onClick = {
                                showShelfPicker = false
                                onMoveToShelf(s.id)
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onUpdate(book.copy(comment = editedComment, status = editedStatus))
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Сохранить") }
                OutlinedButton(
                    onClick = { onDelete(); onDismiss() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Удалить") }
            }
        }
    }
}
