package com.example.myapplication.ui.viewmodel

import com.example.myapplication.data.model.Book

data class BookUiState(
    val allBooks: List<Book> = emptyList(),
    val filteredBooks: List<Book> = emptyList(),
    val favoriteBooks: List<Book> = emptyList(),
    val searchQuery: String = "",
    val selectedGenre: String = "All",
    val selectedStatus: String = "All",
    val sortBy: String = "Title",
    val themeMode: String = "System",
    val showAddEditDialog: Boolean = false,
    val bookToEdit: Book? = null,
    val selectedBookForDetails: Book? = null
) {
    val genres: List<String>
        get() = listOf("All") + allBooks.map { it.genre }.distinct().sorted()

    val statuses: List<String>
        get() = listOf("All", "Reading", "Completed", "Want to Read")

    val currentlyReadingBooks: List<Book>
        get() = allBooks.filter { it.status == "Reading" }

    val completedCount: Int
        get() = allBooks.count { it.status == "Completed" }

    val totalBooksCount: Int
        get() = allBooks.size
}
