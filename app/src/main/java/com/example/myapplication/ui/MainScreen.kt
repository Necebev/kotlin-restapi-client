package com.example.myapplication.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.viewmodel.*
import kotlinx.coroutines.launch

@Composable
fun MainScreen(factory: ViewModelFactory) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val onError: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    val items = listOf("Books", "Categories", "Publishers", "Writers", "Settings")
    val icons = listOf(
        Icons.Default.Book,
        Icons.Default.Category,
        Icons.Default.Publish,
        Icons.Default.Person,
        Icons.Default.Settings
    )
    val routes = listOf("books", "categories", "publishers", "writers", "settings")

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                routes.forEachIndexed { index, route ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = items[index]) },
                        label = { Text(items[index]) },
                        selected = currentRoute?.startsWith(route) == true,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "books",
            modifier = Modifier.padding(innerPadding)
        ) {
            // Books Module
            composable("books") {
                val vm: BookViewModel = viewModel(factory = factory)
                BookListScreen(
                    viewModel = vm,
                    onAddBook = { navController.navigate("book_form") },
                    onBookClick = { id -> navController.navigate("book_detail/$id") },
                    onEditBook = { id -> navController.navigate("book_form?id=$id") },
                    onError = onError
                )
            }
            composable(
                "books/category/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val vm: BookViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id")
                BookListScreen(
                    viewModel = vm,
                    categoryId = id,
                    onAddBook = { navController.navigate("book_form") },
                    onBookClick = { bid -> navController.navigate("book_detail/$bid") },
                    onEditBook = { bid -> navController.navigate("book_form?id=$bid") },
                    onError = onError
                )
            }
            composable(
                "books/publisher/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val vm: BookViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id")
                BookListScreen(
                    viewModel = vm,
                    publisherId = id,
                    onAddBook = { navController.navigate("book_form") },
                    onBookClick = { bid -> navController.navigate("book_detail/$bid") },
                    onEditBook = { bid -> navController.navigate("book_form?id=$bid") },
                    onError = onError
                )
            }
            composable(
                "books/writer/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val vm: BookViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id")
                BookListScreen(
                    viewModel = vm,
                    writerId = id,
                    onAddBook = { navController.navigate("book_form") },
                    onBookClick = { bid -> navController.navigate("book_detail/$bid") },
                    onEditBook = { bid -> navController.navigate("book_form?id=$bid") },
                    onError = onError
                )
            }
            composable(
                "book_detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val vm: BookViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id") ?: ""
                BookDetailScreen(
                    viewModel = vm,
                    bookId = id,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                "book_form?id={id}",
                arguments = listOf(navArgument("id") { nullable = true; type = NavType.StringType })
            ) { backStackEntry ->
                val vm: BookViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id")
                BookFormScreen(
                    viewModel = vm,
                    bookId = id,
                    onNavigateBack = { navController.popBackStack() },
                    onError = onError
                )
            }

            // Categories Module
            composable("categories") {
                val vm: CategoryViewModel = viewModel(factory = factory)
                CategoryListScreen(
                    viewModel = vm,
                    onAddCategory = { navController.navigate("category_form") },
                    onEditCategory = { id -> navController.navigate("category_form?id=$id") },
                    onViewBooks = { id -> navController.navigate("books/category/$id") },
                    onError = onError
                )
            }
            composable(
                "category_form?id={id}",
                arguments = listOf(navArgument("id") { nullable = true; type = NavType.StringType })
            ) { backStackEntry ->
                val vm: CategoryViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id")
                CategoryFormScreen(
                    viewModel = vm,
                    categoryId = id,
                    onNavigateBack = { navController.popBackStack() },
                    onError = onError
                )
            }

            // Publishers Module
            composable("publishers") {
                val vm: PublisherViewModel = viewModel(factory = factory)
                PublisherListScreen(
                    viewModel = vm,
                    onAddPublisher = { navController.navigate("publisher_form") },
                    onEditPublisher = { id -> navController.navigate("publisher_form?id=$id") },
                    onViewBooks = { id -> navController.navigate("books/publisher/$id") },
                    onError = onError
                )
            }
            composable(
                "publisher_form?id={id}",
                arguments = listOf(navArgument("id") { nullable = true; type = NavType.StringType })
            ) { backStackEntry ->
                val vm: PublisherViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id")
                PublisherFormScreen(
                    viewModel = vm,
                    publisherId = id,
                    onNavigateBack = { navController.popBackStack() },
                    onError = onError
                )
            }

            // Writers Module
            composable("writers") {
                val vm: WriterViewModel = viewModel(factory = factory)
                WriterListScreen(
                    viewModel = vm,
                    onAddWriter = { navController.navigate("writer_form") },
                    onEditWriter = { id -> navController.navigate("writer_form?id=$id") },
                    onViewBooks = { id -> navController.navigate("books/writer/$id") },
                    onError = onError
                )
            }
            composable(
                "writer_form?id={id}",
                arguments = listOf(navArgument("id") { nullable = true; type = NavType.StringType })
            ) { backStackEntry ->
                val vm: WriterViewModel = viewModel(factory = factory)
                val id = backStackEntry.arguments?.getString("id")
                WriterFormScreen(
                    viewModel = vm,
                    writerId = id,
                    onNavigateBack = { navController.popBackStack() },
                    onError = onError
                )
            }

            // Settings Module
            composable("settings") {
                val vm: SettingsViewModel = viewModel(factory = factory)
                SettingsScreen(viewModel = vm)
            }
        }
    }
}
