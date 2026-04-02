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
import com.example.myapplication.data.model.Writer
import com.example.myapplication.ui.UiState
import com.example.myapplication.ui.viewmodel.WriterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriterListScreen(
    viewModel: WriterViewModel,
    onAddWriter: () -> Unit,
    onEditWriter: (String) -> Unit,
    onViewBooks: (String) -> Unit,
    onError: (String) -> Unit
) {
    val state by viewModel.writersState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadWriters()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Writers") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddWriter) {
                Icon(Icons.Default.Add, contentDescription = "Add Writer")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val currentState = state) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is UiState.Error -> Text("Error: ${currentState.message}", modifier = Modifier.align(Alignment.Center))
                is UiState.Success -> {
                    if (currentState.data.isEmpty()) {
                        Text("No writers found", modifier = Modifier.align(Alignment.Center))
                    } else {
                        LazyColumn {
                            items(currentState.data) { writer ->
                                ListItem(
                                    headlineContent = { Text(writer.name) },
                                    supportingContent = { writer.bio?.let { Text(it) } },
                                    trailingContent = {
                                        Row {
                                            IconButton(onClick = { onViewBooks(writer.id) }) {
                                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "View Books")
                                            }
                                            IconButton(onClick = { onEditWriter(writer.id) }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { viewModel.deleteWriter(writer.id, onError) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete")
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriterFormScreen(
    viewModel: WriterViewModel,
    writerId: String?,
    onNavigateBack: () -> Unit,
    onError: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val isEdit = writerId != null

    LaunchedEffect(writerId) {
        if (isEdit) {
            isLoading = true
            viewModel.getWriter(writerId!!)?.let {
                name = it.name
                bio = it.bio ?: ""
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (isEdit) "Edit Writer" else "Add Writer") }) }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Writer Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Button(
                    onClick = {
                        val writer = Writer(id = writerId ?: "0", name = name, bio = bio)
                        viewModel.saveWriter(writer, isEdit, onError) {
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = name.isNotBlank()
                ) {
                    Text("Save")
                }
            }
        }
    }
}
