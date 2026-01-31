package com.example.myucp2.data.repository

import androidx.room.withTransaction
import com.example.myucp2.data.database.AppDatabase
import com.example.myucp2.data.entity.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class LibraryRepository(private val db: AppDatabase) {
    private val dao = db.libraryDao()

    fun getAllCategories(): Flow<List<Category>> = dao.getAllCategories()

    fun getBooksByRecursiveCategory(categoryId: Long): Flow<List<Book>> =
        dao.getBooksByRecursiveCategory(categoryId)

    suspend fun insertCategory(name: String, parentId: Long?) {
        if (parentId != null && isCyclic(parentId, null)) {
            throw Exception("Cyclic reference detected!")
        }
        val category = Category(name = name, parentCategoryId = parentId)
        val id = dao.insertCategory(category)
        
        dao.insertAuditLog(AuditLog(
            tableName = "categories",
            recordId = id.toString(),
            action = "INSERT",
            oldData = null,
            newData = category.toString()
        ))
    }

    private suspend fun isCyclic(parentId: Long, targetId: Long?): Boolean {
        var current: Category? = dao.getCategoryById(parentId)
        while (current != null) {
            if (current.categoryId == targetId) return true
            val parent = current.parentCategoryId ?: break
            current = dao.getCategoryById(parent)
        }
        return false
    }

    suspend fun insertBook(title: String, isbn: String, categoryId: Long?) {
        db.withTransaction {
            val book = Book(title = title, isbn = isbn, categoryId = categoryId)
            val bookId = dao.insertBook(book)
            
            // Simulasikan pembuatan ID fisik unik (Physical Asset)
            val physicalId = "PB-" + UUID.randomUUID().toString().take(8).uppercase()
            dao.insertPhysicalBook(PhysicalBook(uniqueId = physicalId, bookId = bookId))

            dao.insertAuditLog(AuditLog(
                tableName = "books",
                recordId = bookId.toString(),
                action = "INSERT",
                oldData = null,
                newData = book.toString()
            ))
        }
    }

    suspend fun simulateMigration() {
        db.withTransaction {
            // Migrasi kategori dummy
            val catId = dao.insertCategory(Category(name = "Sains & Teknologi"))
            val subCatId = dao.insertCategory(Category(name = "Pemrograman Kotlin", parentCategoryId = catId))
            
            // Migrasi buku dummy
            val bookId = dao.insertBook(Book(title = "Mastering Kotlin Coroutines", isbn = "978-123456", categoryId = subCatId))
            dao.insertPhysicalBook(PhysicalBook(uniqueId = "PHYS-001", bookId = bookId))
        }
    }

    suspend fun deleteCategory(categoryId: Long, deleteBooks: Boolean) {
        db.withTransaction {
            val borrowed = dao.getBorrowedBooksInCategory(categoryId)
            if (borrowed.isNotEmpty()) {
                throw Exception("Rollback: Ada buku yang sedang dipinjam dalam kategori ini!")
            }

            val oldCategory = dao.getCategoryById(categoryId)

            if (deleteBooks) {
                dao.softDeleteBooksInCategory(categoryId)
                dao.softDeletePhysicalBooksInCategory(categoryId)
            } else {
                dao.setBooksToNoCategory(categoryId)
            }

            val updatedCategory = oldCategory?.copy(isDeleted = true)
            if (updatedCategory != null) {
                dao.updateCategory(updatedCategory)
                dao.insertAuditLog(AuditLog(
                    tableName = "categories",
                    recordId = categoryId.toString(),
                    action = "SOFT_DELETE",
                    oldData = oldCategory.toString(),
                    newData = updatedCategory.toString()
                ))
            }
        }
    }
}
