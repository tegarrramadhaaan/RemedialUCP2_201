package com.example.myucp2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myucp2.data.entity.Category
import com.example.myucp2.data.entity.Book

@Composable
fun LibraryMainScreen(
    viewModel: LibraryViewModel,
    modifier: Modifier = Modifier
) {
    val categories by viewModel.allCategories.collectAsState()
    val books by viewModel.booksInCategory.collectAsState()
    var showAddCategory by remember { mutableStateOf(false) }
    var showAddBook by remember { mutableStateOf(false) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedCategoryName by remember { mutableStateOf("Semua (Pilih Kategori)") }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            Column {
                SmallFloatingActionButton(
                    onClick = { viewModel.simulateMigration() },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Migrasi Data")
                }
                Spacer(modifier = Modifier.height(8.dp))
                FloatingActionButton(onClick = { showAddBook = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Buku")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Sistem Data Buku Universitas", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            
            Spacer(modifier = Modifier.height(16.dp))

            // Section Kategori
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Kategori Hierarkis", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = { showAddCategory = true }) {
                    Text("+ Kategori")
                }
            }
            
            LazyColumn(modifier = Modifier.height(150.dp).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))) {
                items(categories) { category ->
                    CategoryItem(
                        category = category,
                        isSelected = selectedCategoryId == category.categoryId,
                        onSelect = { 
                            viewModel.selectCategory(category.categoryId)
                            selectedCategoryId = category.categoryId
                            selectedCategoryName = category.name
                        },
                        onDelete = { viewModel.deleteCategory(category.categoryId, false) }
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            // Section Buku
            Text("Hasil Pencarian Rekursif: $selectedCategoryName", 
                style = MaterialTheme.typography.titleMedium, 
                color = MaterialTheme.colorScheme.primary)
            
            if (books.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada buku di kategori ini (termasuk sub-kategori)")
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(books) { book ->
                    BookItem(book)
                }
            }
        }
    }

    // Dialogs
    if (showAddCategory) {
        AddCategoryDialog(
            categories = categories,
            onDismiss = { showAddCategory = false },
            onConfirm = { name, parentId ->
                viewModel.addCategory(name, parentId)
                showAddCategory = false
            }
        )
    }

    if (showAddBook) {
        AddBookDialog(
            categories = categories,
            onDismiss = { showAddBook = false },
            onConfirm = { title, isbn, catId ->
                viewModel.addBook(title, isbn, catId)
                showAddBook = false
            }
        )
    }
}

@Composable
fun CategoryItem(category: Category, isSelected: Boolean, onSelect: () -> Unit, onDelete: () -> Unit) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier.fillMaxWidth().clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(category.name, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                if (category.parentCategoryId != null) {
                    Text("Sub-kategori", style = MaterialTheme.typography.labelSmall)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun BookItem(book: Book) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Badge(containerColor = MaterialTheme.colorScheme.tertiary) { Text("ID FISIK UNIK") }
            }
            Text("ISBN: ${book.isbn}", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Status: TERSEDIA", color = Color(0xFF2E7D32), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun AddBookDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var selectedCatId by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Input Data Buku Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Buku") })
                OutlinedTextField(value = isbn, onValueChange = { isbn = it }, label = { Text("Nomor ISBN") })
                Box {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(categories.find { it.categoryId == selectedCatId }?.name ?: "Pilih Kategori")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat.name) }, onClick = { selectedCatId = cat.categoryId; expanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onConfirm(title, isbn, selectedCatId) }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun AddCategoryDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onConfirm: (String, Long?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedParentId by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Kategori Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kategori") })
                Box {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(categories.find { it.categoryId == selectedParentId }?.name ?: "Tanpa Induk (Kategori Utama)")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("Jadikan Utama") }, onClick = { selectedParentId = null; expanded = false })
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat.name) }, onClick = { selectedParentId = cat.categoryId; expanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onConfirm(name, selectedParentId) }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
