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
import com.example.myapplication.data.model.Publisher
import com.example.myapplication.ui.UiState
import com.example.myapplication.ui.viewmodel.PublisherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublisherListScreen(
    viewModel: PublisherViewModel,
    onAddPublisher: () -> Unit,
    onEditPublisher: (String) -> Unit,
    onViewBooks: (String) -> Unit,
    onError: (String) -> Unit
) {
    val state by viewModel.publishersState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadPublishers()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Publishers") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddPublisher) {
                Icon(Icons.Default.Add, contentDescription = "Add Publisher")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val currentState = state) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is UiState.Error -> Text("Error: ${currentState.message}", modifier = Modifier.align(Alignment.Center))
                is UiState.Success -> {
                    if (currentState.data.isEmpty()) {
                        Text("No publishers found", modifier = Modifier.align(Alignment.Center))
                    } else {
                        LazyColumn {
                            items(currentState.data) { publisher ->
                                ListItem(
                                    headlineContent = { Text(publisher.name) },
                                    trailingContent = {
                                        Row {
                                            IconButton(onClick = { onViewBooks(publisher.id) }) {
                                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "View Books")
                                            }
                                            IconButton(onClick = { onEditPublisher(publisher.id) }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = { viewModel.deletePublisher(publisher.id, onError) }) {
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
fun PublisherFormScreen(
    viewModel: PublisherViewModel,
    publisherId: String?,
    onNavigateBack: () -> Unit,
    onError: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val isEdit = publisherId != null

    LaunchedEffect(publisherId) {
        if (isEdit) {
            isLoading = true
            viewModel.getPublisher(publisherId!!)?.let {
                name = it.name
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (isEdit) "Edit Publisher" else "Add Publisher") }) }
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
                    label = { Text("Publisher Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val publisher = Publisher(id = publisherId ?: "0", name = name)
                        viewModel.savePublisher(publisher, isEdit, onError) {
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
