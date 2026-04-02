package com.example.myapplication.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.data.model.*
import com.example.myapplication.ui.UiState
import com.example.myapplication.ui.viewmodel.BookViewModel
import java.io.ByteArrayOutputStream
import androidx.core.graphics.scale

/**
 * Robustly decodes a Base64 string into a Format Coil understands (Bitmap).
 * Handles metadata prefixes, whitespace, and different Base64 alphabets.
 */
fun decodeBase64ToModel(base64Str: String?): Any? {
    if (base64Str.isNullOrEmpty()) return null
    if (base64Str.startsWith("http")) return base64Str
    
    return try {
        // 1. Clean the string
        val clean = base64Str
            .substringAfter(",") // Strip metadata if present
            .replace("\\s".toRegex(), "") // Strip whitespace/newlines
            .replace("\\/", "/") // Unescape slashes if present
            .trim()
            
        // 2. Decode using default, fallback to URL_SAFE
        val imageBytes = try {
            Base64.decode(clean, Base64.DEFAULT)
        } catch (e: Exception) {
            Base64.decode(clean, Base64.URL_SAFE)
        }

        // 3. Convert to Bitmap
        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
    } catch (e: Exception) {
        null
    }
}

/**
 * Resizes, compresses, and encodes a Bitmap to a clean Base64 string.
 */
fun encodeBitmapToBase64(bitmap: Bitmap): String {
    val outputStream = ByteArrayOutputStream()
    // Limit size to prevent body size limits (800px max)
    val maxDim = 800
    val scaledBitmap = if (bitmap.width > maxDim || bitmap.height > maxDim) {
        val factor = if (bitmap.width > bitmap.height) maxDim.toFloat() / bitmap.width else maxDim.toFloat() / bitmap.height
        bitmap.scale((bitmap.width * factor).toInt(), (bitmap.height * factor).toInt())
    } else {
        bitmap
    }
    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
    return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookListScreen(
    viewModel: BookViewModel,
    categoryId: String? = null,
    publisherId: String? = null,
    writerId: String? = null,
    onAddBook: () -> Unit,
    onBookClick: (String) -> Unit,
    onEditBook: (String) -> Unit,
    onError: (String) -> Unit
) {
    val state by viewModel.booksState.collectAsState()

    LaunchedEffect(categoryId, publisherId, writerId) {
        when {
            categoryId != null -> viewModel.loadBooksByCategory(categoryId)
            publisherId != null -> viewModel.loadBooksByPublisher(publisherId)
            writerId != null -> viewModel.loadBooksByWriter(writerId)
            else -> viewModel.loadBooks()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Books") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddBook) { Icon(Icons.Default.Add, null) }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val currentState = state) {
                is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is UiState.Error -> Text("Error: ${currentState.message}", modifier = Modifier.align(Alignment.Center))
                is UiState.Success -> {
                    if (currentState.data.isEmpty()) {
                        Text("No books", modifier = Modifier.align(Alignment.Center))
                    } else {
                        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize()) {
                            items(currentState.data, key = { it.id }) { book ->
                                BookCard(
                                    book = book,
                                    onClick = { onBookClick(book.id) },
                                    onEdit = { onEditBook(book.id) },
                                    onDelete = { viewModel.deleteBook(book.id, onError) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookCard(book: Book, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.padding(8.dp).fillMaxWidth().clickable { onClick() }) {
        Column {
            val imageModel = remember(book.coverImage) {
                decodeBase64ToModel(book.coverImage) ?: R.drawable.placeholder
            }
            
            AsyncImage(
                model = imageModel,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(150.dp),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.placeholder),
                error = painterResource(R.drawable.placeholder)
            )
            
            Column(Modifier.padding(8.dp)) {
                Text(book.title, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(book.price ?: "Free", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, null) }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(viewModel: BookViewModel, bookId: String, onNavigateBack: () -> Unit) {
    var book by remember { mutableStateOf<Book?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(bookId) {
        book = viewModel.getBook(bookId)
        isLoading = false
    }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text(book?.title ?: "Details") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            ) 
        }
    ) { padding ->
        if (isLoading) Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        else if (book == null) Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Not found") }
        else {
            Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
                val imageModel = remember(book!!.coverImage) {
                    decodeBase64ToModel(book!!.coverImage) ?: R.drawable.placeholder
                }
                AsyncImage(
                    model = imageModel,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(R.drawable.placeholder),
                    error = painterResource(R.drawable.placeholder)
                )
                Spacer(Modifier.height(16.dp))
                Text(book!!.title, style = MaterialTheme.typography.headlineMedium)
                Text("ISBN: ${book!!.ISBN ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                Text("Price: ${book!!.price ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                Text(book!!.content ?: "No description available", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookFormScreen(
    viewModel: BookViewModel,
    bookId: String?,
    onNavigateBack: () -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf("") }
    var publisherId by remember { mutableStateOf("") }
    var writerId by remember { mutableStateOf("") }
    var coverImage by remember { mutableStateOf<String?>(null) }
    var isbn by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    
    var categories by remember { mutableStateOf(emptyList<Category>()) }
    var publishers by remember { mutableStateOf(emptyList<Publisher>()) }
    var writers by remember { mutableStateOf(emptyList<Writer>()) }
    
    var isLoading by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { 
            try {
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    if (bitmap != null) {
                        coverImage = encodeBitmapToBase64(bitmap)
                    }
                }
            } catch (e: Exception) {
                onError("Failed to process image: ${e.message}")
            }
        }
    }

    LaunchedEffect(Unit) {
        categories = viewModel.getCategories()
        publishers = viewModel.getPublishers()
        writers = viewModel.getWriters()
        
        if (bookId != null) {
            isLoading = true
            viewModel.getBook(bookId)?.let {
                title = it.title
                categoryId = it.categoryId
                publisherId = it.publisherId
                writerId = it.writerId
                coverImage = it.coverImage
                isbn = it.ISBN ?: ""
                price = it.price ?: ""
                content = it.content ?: ""
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text(if (bookId == null) "Add Book" else "Edit Book") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            ) 
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Image Picker
                Card(Modifier.fillMaxWidth().height(200.dp).clickable { launcher.launch("image/*") }) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        if (coverImage != null) {
                            val model = remember(coverImage) {
                                decodeBase64ToModel(coverImage)
                            }
                            AsyncImage(
                                model = model, 
                                contentDescription = null, 
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                                placeholder = painterResource(R.drawable.placeholder),
                                error = painterResource(R.drawable.placeholder)
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Image, null, modifier = Modifier.size(48.dp))
                                Text("Tap to select cover")
                            }
                        }
                    }
                }
                
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = isbn, onValueChange = { isbn = it }, label = { Text("ISBN") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                
                // Dropdowns
                DropdownSelector("Category", categories.map { it.id to it.name }, categoryId) { categoryId = it }
                DropdownSelector("Publisher", publishers.map { it.id to it.name }, publisherId) { publisherId = it }
                DropdownSelector("Writer", writers.map { it.id to it.name }, writerId) { writerId = it }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val book = Book(bookId ?: "0", writerId, publisherId, categoryId, title, coverImage, isbn, price, content)
                        viewModel.saveBook(book, bookId != null, onError) { onNavigateBack() }
                    }, 
                    modifier = Modifier.fillMaxWidth(),
                    enabled = title.isNotBlank() && categoryId.isNotBlank() && publisherId.isNotBlank() && writerId.isNotBlank()
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(label: String, options: List<Pair<String, String>>, selectedId: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = options.find { it.first == selectedId }?.second ?: "Select $label"

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onSelect(id)
                        expanded = false
                    }
                )
            }
        }
    }
}
