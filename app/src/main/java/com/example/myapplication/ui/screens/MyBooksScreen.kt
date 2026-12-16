package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.Book
import com.example.myapplication.ui.viewmodel.BookUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBooksScreen(
    uiState: BookUiState,
    onSearchQueryChange: (String) -> Unit,
    onGenreSelect: (String) -> Unit,
    onStatusSelect: (String) -> Unit,
    onSortSelect: (String) -> Unit,
    onBookClick: (Book) -> Unit,
    onFavoriteClick: (Book) -> Unit,
    onResetFilters: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Izlew (kitap atı, avtor, janr)...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Filter Chips (Genre)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.genres) { genre ->
                FilterChip(
                    selected = uiState.selectedGenre == genre,
                    onClick = { onGenreSelect(genre) },
                    label = { Text(genre) }
                )
            }
        }

        // Filter Chips (Status)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.statuses) { status ->
                FilterChip(
                    selected = uiState.selectedStatus == status,
                    onClick = { onStatusSelect(status) },
                    label = { Text(status) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tawılǵan kitaplar: ${uiState.filteredBooks.size}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (uiState.searchQuery.isNotEmpty() || uiState.selectedGenre != "All" || uiState.selectedStatus != "All") {
                TextButton(onClick = onResetFilters) {
                    Text("Tazalaw")
                }
            }
        }

        if (uiState.filteredBooks.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kitaplar tabılmadı",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.filteredBooks) { book ->
                    BookListItem(
                        book = book,
                        onClick = { onBookClick(book) },
                        onFavoriteClick = { onFavoriteClick(book) }
                    )
                }
            }
        }
    }
}
