package com.example.myucp2.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "authors")
data class Author(
    @PrimaryKey(autoGenerate = true) val authorId: Long = 0,
    val name: String
)

@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["categoryId"],
            childColumns = ["parentCategoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("parentCategoryId")]
)
data class Category(
    @PrimaryKey(autoGenerate = true) val categoryId: Long = 0,
    val name: String,
    val parentCategoryId: Long? = null,
    val isDeleted: Boolean = false // Soft Delete
)

@Entity(
    tableName = "books",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["categoryId"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId")]
)
data class Book(
    @PrimaryKey(autoGenerate = true) val bookId: Long = 0,
    val title: String,
    val isbn: String,
    val categoryId: Long?,
    val isDeleted: Boolean = false // Soft Delete
)

@Entity(
    tableName = "book_author_cross_ref",
    primaryKeys = ["bookId", "authorId"],
    foreignKeys = [
        ForeignKey(entity = Book::class, parentColumns = ["bookId"], childColumns = ["bookId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Author::class, parentColumns = ["authorId"], childColumns = ["authorId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class BookAuthorCrossRef(
    val bookId: Long,
    val authorId: Long
)

@Entity(
    tableName = "physical_books",
    foreignKeys = [
        ForeignKey(entity = Book::class, parentColumns = ["bookId"], childColumns = ["bookId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("bookId")]
)
data class PhysicalBook(
    @PrimaryKey val uniqueId: String,
    val bookId: Long,
    val status: String = "AVAILABLE", // AVAILABLE, BORROWED
    val isDeleted: Boolean = false
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val logId: Long = 0,
    val tableName: String,
    val recordId: String,
    val action: String, // INSERT, UPDATE, DELETE
    val oldData: String?,
    val newData: String?,
    val timestamp: Long = System.currentTimeMillis()
)
