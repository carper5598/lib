package com.example.minilibrary.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.minilibrary.data.Book
import com.example.minilibrary.data.Shelf
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.longPressDraggableHandle
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun ShelfRow(
    shelfWithBooks: ShelfWithBooks,
    onBookClick: (Book) -> Unit,
    onShelfMenu: (Shelf) -> Unit,
    onReorder: (Int, Int) -> Unit
) {
    val books = shelfWithBooks.books
    val lazyListState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current

    val reorderState = rememberReorderableLazyListState(lazyListState) { from, to ->
        onReorder(from.index, to.index)
    }

    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                shelfWithBooks.shelf.name,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { onShelfMenu(shelfWithBooks.shelf) }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Меню полки")
            }
        }

        Box(
            Modifier.fillMaxWidth().height(180.dp)
        ) {
            if (books.isEmpty()) {
                Text(
                    "Пусто — нажмите + чтобы добавить книгу",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            LazyRow(
                state = lazyListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                items(books, key = { it.id }) { book ->
                    ReorderableItem(reorderState, key = book.id) { isDragging ->
                        BookSpine(
                            book = book,
                            isDragging = isDragging,
                            onClick = { onBookClick(book) },
                            modifier = Modifier.longPressDraggableHandle(
                                onDragStarted = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            )
                        )
                    }
                }
            }
        }

        // «Доска» полки
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.outline,
                            MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                )
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun BookSpine(
    book: Book,
    isDragging: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(if (isDragging) 1.06f else 1f, label = "scale")
    Card(
        onClick = onClick,
        modifier = modifier
            .width(44.dp)
            .height(150.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(3.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDragging) 12.dp else 3.dp
        )
    ) {
        PhotoOrFallback(
            path = book.spinePhoto,
            label = book.title,
            fallbackColor = bookColor(book.id)
        )
    }
}
