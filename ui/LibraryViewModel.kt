package com.example.minilibrary.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.minilibrary.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ShelfWithBooks(val shelf: Shelf, val books: List<Book>)

class LibraryViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = LibraryDatabase.get(app).dao()

    val shelvesWithBooks: StateFlow<List<ShelfWithBooks>> =
        combine(dao.shelvesFlow(), dao.booksFlow()) { shelves, books ->
            shelves.map { s ->
                ShelfWithBooks(
                    s,
                    books.filter { it.shelfId == s.id }.sortedBy { it.positionInShelf }
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            if (dao.shelvesFlow().first().isEmpty()) {
                dao.insertShelf(Shelf(name = "Моя полка", position = 0))
            }
        }
    }

    fun addShelf(name: String) = viewModelScope.launch {
        val max = dao.maxShelfPosition() ?: -1
        dao.insertShelf(Shelf(name = name, position = max + 1))
    }

    fun renameShelf(shelf: Shelf, newName: String) = viewModelScope.launch {
        dao.updateShelf(shelf.copy(name = newName))
    }

    fun deleteShelf(shelf: Shelf) = viewModelScope.launch { dao.deleteShelf(shelf) }

    fun addBook(
        shelfId: Long,
        title: String,
        author: String,
        comment: String,
        status: BookStatus,
        front: String?,
        back: String?,
        spine: String?
    ) = viewModelScope.launch {
        val maxPos = dao.maxPositionInShelf(shelfId) ?: -1
        dao.insertBook(
            Book(
                shelfId = shelfId,
                title = title,
                author = author,
                comment = comment,
                status = status,
                frontPhoto = front,
                backPhoto = back,
                spinePhoto = spine,
                positionInShelf = maxPos + 1
            )
        )
    }

    fun updateBook(book: Book) = viewModelScope.launch { dao.updateBook(book) }
    fun deleteBook(book: Book) = viewModelScope.launch { dao.deleteBook(book) }

    fun reorderInShelf(shelfId: Long, from: Int, to: Int) = viewModelScope.launch {
        val current = dao.booksInShelf(shelfId)
        if (from !in current.indices || to !in current.indices) return@launch
        val list = current.toMutableList()
        val item = list.removeAt(from)
        list.add(to, item)
        list.forEachIndexed { i, b ->
            if (b.positionInShelf != i) dao.updateBookPosition(b.id, i)
        }
    }

    fun moveBookToShelf(book: Book, targetShelfId: Long) = viewModelScope.launch {
        val max = dao.maxPositionInShelf(targetShelfId) ?: -1
        dao.moveBook(book.id, targetShelfId, max + 1)
    }
}
