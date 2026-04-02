package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val currentBaseUrl by viewModel.baseUrl.collectAsState()
    var baseUrl by remember(currentBaseUrl) { mutableStateOf(currentBaseUrl) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Network Configuration", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                label = { Text("Base URL") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("http://10.0.2.2/") }
            )
            Button(
                onClick = { viewModel.updateBaseUrl(baseUrl) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Configuration")
            }
            Text(
                "Default is http://10.0.2.2/ for Android Emulator local server access.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
