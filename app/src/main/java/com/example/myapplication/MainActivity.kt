package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.viewmodel.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = application as LibraryApplication
            val factory = ViewModelFactory(app.libraryRepository, app.baseUrlRepository)

            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(factory)
                }
            }
        }
    }
}

@Composable
fun MainScreen(factory: ViewModelFactory) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val items = listOf("Books", "Categories", "Publishers", "Writers", "Settings")
    val icons = listOf(Icons.Default.Book, Icons.Default.Category, Icons.Default.Publish, Icons.Default.Person, Icons.Default.Settings)
    val routes = listOf("books", "categories", "publishers", "writers", "settings")

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                routes.forEachIndexed { index, route ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = items[index]) },
                        label = { Text(items[index]) },
                        selected = currentRoute?.startsWith(route) == true,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        val showError: (String) -> Unit = { message ->
            scope.launch { snackbarHostState.showSnackbar(message) }
        }

        NavHost(
            navController = navController,
            startDestination = "books",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("books") {
                val vm: BookViewModel = viewModel(factory = factory)
                BookListScreen(
                    viewModel = vm,
                    onAddBook = { navController.navigate("book_form") },
                    onBookClick = { id -> navController.navigate("book_detail/$id") },
                    onEditBook = { id -> navController.navigate("book_form?id=$id") },
                    onError = showError
                )
            }
            composable("book_detail/{id}") { backStackEntry ->
                val vm: BookViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id")!!
                BookDetailScreen(viewModel = vm, bookId = id, onNavigateBack = { navController.popBackStack() })
            }
            composable("book_form?id={id}", arguments = listOf(navArgument("id") { nullable = true })) { backStackEntry ->
                val vm: BookViewModel = viewModel(factory = factory)
                BookFormScreen(viewModel = vm, bookId = backStackEntry.arguments?.getString("id"), onNavigateBack = { navController.popBackStack() }, onError = showError)
            }

            composable("categories") {
                val vm: CategoryViewModel = viewModel(factory = factory)
                CategoryListScreen(vm, { navController.navigate("category_form") }, { id -> navController.navigate("category_form?id=$id") }, { id -> navController.navigate("books/category/$id") }, showError)
            }
            composable("category_form?id={id}", arguments = listOf(navArgument("id") { nullable = true })) { backStackEntry ->
                val vm: CategoryViewModel = viewModel(factory = factory)
                CategoryFormScreen(vm, backStackEntry.arguments?.getString("id"), { navController.popBackStack() }, showError)
            }

            composable("publishers") {
                val vm: PublisherViewModel = viewModel(factory = factory)
                PublisherListScreen(vm, { navController.navigate("publisher_form") }, { id -> navController.navigate("publisher_form?id=$id") }, { id -> navController.navigate("books/publisher/$id") }, showError)
            }
            composable("publisher_form?id={id}", arguments = listOf(navArgument("id") { nullable = true })) { backStackEntry ->
                val vm: PublisherViewModel = viewModel(factory = factory)
                PublisherFormScreen(vm, backStackEntry.arguments?.getString("id"), { navController.popBackStack() }, showError)
            }

            composable("writers") {
                val vm: WriterViewModel = viewModel(factory = factory)
                WriterListScreen(vm, { navController.navigate("writer_form") }, { id -> navController.navigate("writer_form?id=$id") }, { id -> navController.navigate("books/writer/$id") }, showError)
            }
            composable("writer_form?id={id}", arguments = listOf(navArgument("id") { nullable = true })) { backStackEntry ->
                val vm: WriterViewModel = viewModel(factory = factory)
                WriterFormScreen(vm, backStackEntry.arguments?.getString("id"), { navController.popBackStack() }, showError)
            }

            composable("settings") {
                val vm: SettingsViewModel = viewModel(factory = factory)
                SettingsScreen(vm)
            }

            // Relational Book routes
            composable("books/category/{id}") { bse ->
                val vm: BookViewModel = viewModel(factory = factory)
                BookListScreen(vm, categoryId = bse.arguments?.getString("id"), onAddBook = {}, onBookClick = {}, onEditBook = {}, onError = showError)
            }
            composable("books/publisher/{id}") { bse ->
                val vm: BookViewModel = viewModel(factory = factory)
                BookListScreen(vm, publisherId = bse.arguments?.getString("id"), onAddBook = {}, onBookClick = {}, onEditBook = {}, onError = showError)
            }
            composable("books/writer/{id}") { bse ->
                val vm: BookViewModel = viewModel(factory = factory)
                BookListScreen(vm, writerId = bse.arguments?.getString("id"), onAddBook = {}, onBookClick = {}, onEditBook = {}, onError = showError)
            }
        }
    }
}
