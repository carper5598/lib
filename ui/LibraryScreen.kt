package com.example.minilibrary.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.minilibrary.data.Book
import com.example.minilibrary.data.Shelf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(viewModel: LibraryViewModel = viewModel()) {
    val shelves by viewModel.shelvesWithBooks.collectAsStateWithLifecycle()
    var showAddBook by remember { mutableStateOf(false) }
    var showAddShelf by remember { mutableStateOf(false) }
    var shelfMenuFor by remember { mutableStateOf<Shelf?>(null) }
    var renameShelf by remember { mutableStateOf<Shelf?>(null) }
    var detailBook by remember { mutableStateOf<Book?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Моя библиотека") },
                actions = {
                    IconButton(onClick = { showAddShelf = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Новая полка")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddBook = true }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить книгу")
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { padding ->
        if (shelves.isEmpty()) {
            Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("Пока нет полок") }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(shelves, key = { it.shelf.id }) { swb ->
                    ShelfRow(
                        shelfWithBooks = swb,
                        onBookClick = { detailBook = it },
                        onShelfMenu = { shelfMenuFor = it },
                        onReorder = { from, to ->
                            viewModel.reorderInShelf(swb.shelf.id, from, to)
                        }
                    )
                }
            }
        }
    }

    if (showAddBook && shelves.isNotEmpty()) {
        AddBookDialog(
            shelves = shelves.map { it.shelf },
            onDismiss = { showAddBook = false },
            onAdd = { shelfId, title, author, comment, status, front, back, spine ->
                viewModel.addBook(shelfId, title, author, comment, status, front, back, spine)
                showAddBook = false
            }
        )
    }

    if (showAddShelf) {
        AddShelfDialog(
            onDismiss = { showAddShelf = false },
            onAdd = { name ->
                viewModel.addShelf(name)
                showAddShelf = false
            }
        )
    }

    shelfMenuFor?.let { shelf ->
        AlertDialog(
            onDismissRequest = { shelfMenuFor = null },
            title = { Text(shelf.name) },
            text = { Text("Действия с полкой") },
            confirmButton = {
                TextButton(onClick = {
                    shelfMenuFor = null
                    renameShelf = shelf
                }) { Text("Переименовать") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        shelfMenuFor = null
                        viewModel.deleteShelf(shelf)
                    }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
                    TextButton(onClick = { shelfMenuFor = null }) { Text("Закрыть") }
                }
            }
        )
    }

    renameShelf?.let { shelf ->
        var name by remember(shelf.id) { mutableStateOf(shelf.name) }
        AlertDialog(
            onDismissRequest = { renameShelf = null },
            title = { Text("Переименовать полку") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название (категория)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) viewModel.renameShelf(shelf, name.trim())
                        renameShelf = null
                    },
                    enabled = name.isNotBlank()
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { renameShelf = null }) { Text("Отмена") }
            }
        )
    }

    detailBook?.let { book ->
        BookDetailSheet(
            book = book,
            allShelves = shelves.map { it.shelf },
            onDismiss = { detailBook = null },
            onUpdate = { viewModel.updateBook(it) },
            onDelete = { viewModel.deleteBook(book) },
            onMoveToShelf = { shelfId ->
                viewModel.moveBookToShelf(book, shelfId)
                detailBook = null
            }
        )
    }
}

@Composable
private fun AddShelfDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая полка") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Название (категория)") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onAdd(name.trim()) },
                enabled = name.isNotBlank()
            ) { Text("Создать") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
