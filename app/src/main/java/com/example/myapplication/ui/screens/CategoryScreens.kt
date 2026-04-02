package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.Category
import com.example.myapplication.ui.UiState
import com.example.myapplication.ui.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    viewModel: CategoryViewModel,
    onAddCategory: () -> Unit,
    onEditCategory: (String) -> Unit,
    onViewBooks: (String) -> Unit,
    onError: (String) -> Unit
) {
    val state by viewModel.categoriesState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Categories") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCategory) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val currentState = state) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is UiState.Error -> Column(modifier = Modifier.align(Alignment.Center)) {
                    Text("Refresh error")
                    Button(onClick = { viewModel.loadCategories() }) { Text("Retry") }
                }
                is UiState.Success -> {
                    LazyColumn {
                        items(currentState.data) { category ->
                            ListItem(
                                headlineContent = { Text(category.name) },
                                trailingContent = {
                                    Row {
                                        IconButton(onClick = { onViewBooks(category.id) }) {
                                            Icon(Icons.AutoMirrored.Filled.MenuBook, null)
                                        }
                                        IconButton(onClick = { onEditCategory(category.id) }) {
                                            Icon(Icons.Default.Edit, null)
                                        }
                                        IconButton(onClick = { viewModel.deleteCategory(category.id, onError) }) {
                                            Icon(Icons.Default.Delete, null)
                                        }
                                    }
                                }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryFormScreen(
    viewModel: CategoryViewModel,
    categoryId: String?,
    onNavigateBack: () -> Unit,
    onError: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(categoryId) {
        if (categoryId != null) {
            isLoading = true
            viewModel.getCategory(categoryId)?.let { name = it.name }
            isLoading = false
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text(if (categoryId == null) "Add" else "Edit") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                viewModel.saveCategory(Category(categoryId ?: "0", name), categoryId != null, onError) { onNavigateBack() }
            }, modifier = Modifier.fillMaxWidth(), enabled = name.isNotBlank()) {
                Text("Save")
            }
        }
    }
}
