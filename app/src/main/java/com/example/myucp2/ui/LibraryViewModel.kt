package com.example.myucp2.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myucp2.data.database.AppDatabase
import com.example.myucp2.data.entity.Book
import com.example.myucp2.data.entity.Category
import com.example.myucp2.data.repository.LibraryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: LibraryRepository
    val allCategories: StateFlow<List<Category>>
    
    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val booksInCategory: StateFlow<List<Book>>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = LibraryRepository(db)
        
        allCategories = repository.getAllCategories()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        booksInCategory = _selectedCategoryId.flatMapLatest { id ->
            if (id != null) repository.getBooksByRecursiveCategory(id)
            else kotlinx.coroutines.flow.flowOf(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun selectCategory(id: Long) {
        _selectedCategoryId.value = id
    }

    fun addCategory(name: String, parentId: Long?) {
        viewModelScope.launch {
            try {
                repository.insertCategory(name, parentId)
            } catch (e: Exception) {
                // Log error
            }
        }
    }

    fun addBook(title: String, isbn: String, categoryId: Long?) {
        viewModelScope.launch {
            try {
                repository.insertBook(title, isbn, categoryId)
            } catch (e: Exception) {
                // Log error
            }
        }
    }

    fun simulateMigration() {
        viewModelScope.launch {
            repository.simulateMigration()
        }
    }

    fun deleteCategory(id: Long, deleteBooks: Boolean) {
        viewModelScope.launch {
            try {
                repository.deleteCategory(id, deleteBooks)
            } catch (e: Exception) {
                // Rollback akan ditangani oleh transaction di repository
            }
        }
    }
}
