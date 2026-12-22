package com.example.minilibrary.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    @Query("SELECT * FROM shelves ORDER BY position ASC")
    fun shelvesFlow(): Flow<List<Shelf>>

    @Query("SELECT * FROM books ORDER BY shelfId, positionInShelf ASC")
    fun booksFlow(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE shelfId = :shelfId ORDER BY positionInShelf ASC")
    suspend fun booksInShelf(shelfId: Long): List<Book>

    @Insert
    suspend fun insertShelf(shelf: Shelf): Long

    @Update
    suspend fun updateShelf(shelf: Shelf)

    @Delete
    suspend fun deleteShelf(shelf: Shelf)

    @Insert
    suspend fun insertBook(book: Book): Long

    @Update
    suspend fun updateBook(book: Book)

    @Delete
    suspend fun deleteBook(book: Book)

    @Query("SELECT MAX(positionInShelf) FROM books WHERE shelfId = :shelfId")
    suspend fun maxPositionInShelf(shelfId: Long): Int?

    @Query("SELECT MAX(position) FROM shelves")
    suspend fun maxShelfPosition(): Int?

    @Query("UPDATE books SET positionInShelf = :position WHERE id = :bookId")
    suspend fun updateBookPosition(bookId: Long, position: Int)

    @Query("UPDATE books SET shelfId = :shelfId, positionInShelf = :position WHERE id = :bookId")
    suspend fun moveBook(bookId: Long, shelfId: Long, position: Int)
}
