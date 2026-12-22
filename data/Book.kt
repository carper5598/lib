package com.example.minilibrary.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "books",
    foreignKeys = [
        ForeignKey(
            entity = Shelf::class,
            parentColumns = ["id"],
            childColumns = ["shelfId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("shelfId")]
)
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shelfId: Long,
    val title: String,
    val author: String = "",
    val comment: String = "",
    val status: BookStatus,
    val spinePhoto: String? = null,
    val frontPhoto: String? = null,
    val backPhoto: String? = null,
    val positionInShelf: Int,
    val createdAt: Long = System.currentTimeMillis()
)
