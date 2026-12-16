package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.Book
import com.example.myapplication.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class BookViewModel(private val repository: BookRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(BookUiState())
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()

    init {
        repository.books.onEach { books ->
            _uiState.update { currentState ->
                val updatedState = currentState.copy(
                    allBooks = books,
                    favoriteBooks = books.filter { it.isFavorite }
                )
                applyFiltersAndSorting(updatedState)
            }
        }.launchIn(viewModelScope)
    }

    fun setSearchQuery(query: String) {
        _uiState.update { currentState ->
            applyFiltersAndSorting(currentState.copy(searchQuery = query))
        }
    }

    fun setSelectedGenre(genre: String) {
        _uiState.update { currentState ->
            applyFiltersAndSorting(currentState.copy(selectedGenre = genre))
        }
    }

    fun setSelectedStatus(status: String) {
        _uiState.update { currentState ->
            applyFiltersAndSorting(currentState.copy(selectedStatus = status))
        }
    }

    fun setSortBy(sortBy: String) {
        _uiState.update { currentState ->
            applyFiltersAndSorting(currentState.copy(sortBy = sortBy))
        }
    }

    fun setThemeMode(mode: String) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun openAddBookDialog() {
        _uiState.update { it.copy(showAddEditDialog = true, bookToEdit = null) }
    }

    fun openEditBookDialog(book: Book) {
        _uiState.update { it.copy(showAddEditDialog = true, bookToEdit = book) }
    }

    fun closeAddEditDialog() {
        _uiState.update { it.copy(showAddEditDialog = false, bookToEdit = null) }
    }

    fun selectBookForDetails(book: Book?) {
        _uiState.update { it.copy(selectedBookForDetails = book) }
    }

    fun toggleFavorite(book: Book) {
        repository.toggleFavorite(book.id)
        if (_uiState.value.selectedBookForDetails?.id == book.id) {
            _uiState.update { state ->
                state.selectedBookForDetails?.let { current ->
                    state.copy(selectedBookForDetails = current.copy(isFavorite = !current.isFavorite))
                } ?: state
            }
        }
    }

    fun saveBook(
        id: String?,
        title: String,
        author: String,
        genre: String,
        colorHex: Long,
        rating: Float,
        status: String,
        totalPages: Int,
        pagesRead: Int,
        notes: String
    ) {
        repository.saveBook(id, title, author, genre, colorHex, rating, status, totalPages, pagesRead, notes)
        closeAddEditDialog()
    }

    fun deleteBook(book: Book) {
        repository.deleteBook(book.id)
        if (_uiState.value.selectedBookForDetails?.id == book.id) {
            selectBookForDetails(null)
        }
    }

    fun updateReadingProgress(book: Book, pagesRead: Int, status: String) {
        repository.updateReadingProgress(book.id, pagesRead, status)
        if (_uiState.value.selectedBookForDetails?.id == book.id) {
            _uiState.update { state ->
                state.selectedBookForDetails?.let { current ->
                    state.copy(selectedBookForDetails = current.copy(pagesRead = pagesRead, status = status))
                } ?: state
            }
        }
    }

    fun resetToSampleData() {
        repository.resetToSampleData()
    }

    fun clearAllBooks() {
        repository.clearAllBooks()
    }

    private fun applyFiltersAndSorting(state: BookUiState): BookUiState {
        var result = state.allBooks

        if (state.searchQuery.isNotBlank()) {
            val q = state.searchQuery.trim().lowercase()
            result = result.filter {
                it.title.lowercase().contains(q) || it.author.lowercase().contains(q) || it.genre.lowercase().contains(q)
            }
        }

        if (state.selectedGenre != "All") {
            result = result.filter { it.genre == state.selectedGenre }
        }

        if (state.selectedStatus != "All") {
            result = result.filter { it.status == state.selectedStatus }
        }

        result = when (state.sortBy) {
            "Rating" -> result.sortedByDescending { it.rating }
            "Progress" -> result.sortedByDescending { it.progress }
            else -> result.sortedBy { it.title }
        }

        return state.copy(filteredBooks = result)
    }
}

class ViewModelFactory(private val repository: BookRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookViewModel::class.java)) {
            return BookViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
