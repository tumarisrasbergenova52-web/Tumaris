package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.components.AddEditBookDialog
import com.example.myapplication.ui.screens.BookDetailsScreen
import com.example.myapplication.ui.screens.FavoritesScreen
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.screens.MyBooksScreen
import com.example.myapplication.ui.screens.SettingsScreen
import com.example.myapplication.ui.theme.BookNestTheme
import com.example.myapplication.ui.viewmodel.BookViewModel
import com.example.myapplication.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BookNestApp()
        }
    }
}

sealed class NavItem(
    val route: String,
    val title: String,
    val topBarTitle: String,
    val icon: ImageVector
) {
    data object Home : NavItem("home", "Home", "BookNest – Bas bet", Icons.Default.Home)
    data object MyBooks : NavItem("my_books", "My Books", "Kitaplarım", Icons.AutoMirrored.Filled.MenuBook)
    data object Favorites : NavItem("favorites", "Favorites", "Tanlanǵanlar", Icons.Default.Favorite)
    data object Settings : NavItem("settings", "Settings", "Sazlawlar", Icons.Default.Settings)
}

val navItems = listOf(
    NavItem.Home,
    NavItem.MyBooks,
    NavItem.Favorites,
    NavItem.Settings
)

private fun navigateToTab(navController: NavHostController, route: String) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    if (currentRoute != route) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookNestApp() {
    val context = LocalContext.current
    val app = context.applicationContext as? BookApplication
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavItem.Home.route
    val currentNavItem = navItems.find { it.route == currentRoute } ?: NavItem.Home

    if (app == null) {
        MaterialTheme {
            Scaffold { innerPadding ->
                Text(
                    text = "BookApplication tabılmadı.",
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
        return
    }

    val viewModel: BookViewModel = viewModel(
        factory = ViewModelFactory(app.repository)
    )
    val uiState by viewModel.uiState.collectAsState()

    BookNestTheme(themeMode = uiState.themeMode) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = currentNavItem.topBarTitle,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { navigateToTab(navController, item.route) },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) }
                        )
                    }
                }
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = currentRoute == NavItem.Home.route || currentRoute == NavItem.MyBooks.route,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    FloatingActionButton(
                        onClick = { viewModel.openAddBookDialog() },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Book"
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavItem.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(NavItem.Home.route) {
                    HomeScreen(
                        uiState = uiState,
                        onBookClick = { viewModel.selectBookForDetails(it) },
                        onFavoriteClick = { viewModel.toggleFavorite(it) },
                        onAddBookClick = { viewModel.openAddBookDialog() },
                        onNavigateToLibrary = {
                            navigateToTab(navController, NavItem.MyBooks.route)
                        }
                    )
                }

                composable(NavItem.MyBooks.route) {
                    MyBooksScreen(
                        uiState = uiState,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onGenreSelect = { viewModel.setSelectedGenre(it) },
                        onStatusSelect = { viewModel.setSelectedStatus(it) },
                        onSortSelect = { viewModel.setSortBy(it) },
                        onBookClick = { viewModel.selectBookForDetails(it) },
                        onFavoriteClick = { viewModel.toggleFavorite(it) },
                        onResetFilters = {
                            viewModel.setSearchQuery("")
                            viewModel.setSelectedGenre("All")
                            viewModel.setSelectedStatus("All")
                        }
                    )
                }

                composable(NavItem.Favorites.route) {
                    FavoritesScreen(
                        uiState = uiState,
                        onBookClick = { viewModel.selectBookForDetails(it) },
                        onFavoriteClick = { viewModel.toggleFavorite(it) }
                    )
                }

                composable(NavItem.Settings.route) {
                    SettingsScreen(
                        uiState = uiState,
                        onThemeModeSelect = { viewModel.setThemeMode(it) },
                        onResetSampleData = { viewModel.resetToSampleData() },
                        onClearAllBooks = { viewModel.clearAllBooks() }
                    )
                }
            }

            if (uiState.showAddEditDialog) {
                AddEditBookDialog(
                    bookToEdit = uiState.bookToEdit,
                    onDismiss = { viewModel.closeAddEditDialog() },
                    onSave = { id, title, author, genre, color, rating, status, totalPages, pagesRead, notes ->
                        viewModel.saveBook(
                            id, title, author, genre, color, rating, status, totalPages, pagesRead, notes
                        )
                    }
                )
            }

            uiState.selectedBookForDetails?.let { selectedBook ->
                BookDetailsScreen(
                    book = selectedBook,
                    onDismiss = { viewModel.selectBookForDetails(null) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onUpdateProgress = { book, pagesRead, status ->
                        viewModel.updateReadingProgress(book, pagesRead, status)
                    },
                    onEditBook = { viewModel.openEditBookDialog(it) },
                    onDeleteBook = { viewModel.deleteBook(it) }
                )
            }
        }
    }
}
