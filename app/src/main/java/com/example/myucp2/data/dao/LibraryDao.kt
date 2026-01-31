package com.example.myucp2.data.dao

import androidx.room.*
import com.example.myucp2.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    // Author
    @Insert
    suspend fun insertAuthor(author: Author): Long

    @Query("SELECT * FROM authors")
    fun getAllAuthors(): Flow<List<Author>>

    // Category
    @Insert
    suspend fun insertCategory(category: Category): Long

    @Query("SELECT * FROM categories WHERE isDeleted = 0")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE categoryId = :id")
    suspend fun getCategoryById(id: Long): Category?

    @Update
    suspend fun updateCategory(category: Category)

    // Recursive search for all subcategory IDs
    // Note: Recursive CTE support depends on SQLite version, usually fine on modern Android
    @Query("""
        WITH RECURSIVE subcategories AS (
            SELECT categoryId FROM categories WHERE categoryId = :rootId
            UNION ALL
            SELECT c.categoryId FROM categories c
            INNER JOIN subcategories s ON c.parentCategoryId = s.categoryId
        )
        SELECT * FROM books WHERE categoryId IN subcategories AND isDeleted = 0
    """)
    fun getBooksByRecursiveCategory(rootId: Long): Flow<List<Book>>

    // Book
    @Insert
    suspend fun insertBook(book: Book): Long

    @Update
    suspend fun updateBook(book: Book)

    @Insert
    suspend fun insertBookAuthorCrossRef(crossRef: BookAuthorCrossRef)

    // Physical Book
    @Insert
    suspend fun insertPhysicalBook(physicalBook: PhysicalBook)

    @Update
    suspend fun updatePhysicalBook(physicalBook: PhysicalBook)

    @Query("""
        SELECT pb.* FROM physical_books pb
        JOIN books b ON pb.bookId = b.bookId
        WHERE b.categoryId IN (
            WITH RECURSIVE subcategories AS (
                SELECT categoryId FROM categories WHERE categoryId = :categoryId
                UNION ALL
                SELECT c.categoryId FROM categories c
                INNER JOIN subcategories s ON c.parentCategoryId = s.categoryId
            )
            SELECT categoryId FROM subcategories
        ) AND pb.status = 'BORROWED' AND pb.isDeleted = 0
    """)
    suspend fun getBorrowedBooksInCategory(categoryId: Long): List<PhysicalBook>

    @Query("UPDATE books SET categoryId = NULL WHERE categoryId = :categoryId")
    suspend fun setBooksToNoCategory(categoryId: Long)

    @Query("UPDATE books SET isDeleted = 1 WHERE categoryId = :categoryId")
    suspend fun softDeleteBooksInCategory(categoryId: Long)

    @Query("UPDATE physical_books SET isDeleted = 1 WHERE bookId IN (SELECT bookId FROM books WHERE categoryId = :categoryId)")
    suspend fun softDeletePhysicalBooksInCategory(categoryId: Long)

    // Audit Log
    @Insert
    suspend fun insertAuditLog(log: AuditLog)
}
