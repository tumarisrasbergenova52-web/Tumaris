package com.example.myapplication.data.repository

import com.example.myapplication.data.model.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class BookRepository {
    private val _books = MutableStateFlow<List<Book>>(getInitialSampleBooks())
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    fun toggleFavorite(bookId: String) {
        _books.value = _books.value.map { book ->
            if (book.id == bookId) {
                book.copy(isFavorite = !book.isFavorite)
            } else {
                book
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
        val currentList = _books.value.toMutableList()
        if (id != null) {
            val index = currentList.indexOfFirst { it.id == id }
            if (index != -1) {
                val existing = currentList[index]
                currentList[index] = existing.copy(
                    title = title,
                    author = author,
                    genre = genre,
                    colorHex = colorHex,
                    rating = rating,
                    status = status,
                    totalPages = totalPages,
                    pagesRead = pagesRead,
                    notes = notes
                )
            }
        } else {
            val newBook = Book(
                id = UUID.randomUUID().toString(),
                title = title,
                author = author,
                genre = genre,
                colorHex = colorHex,
                rating = rating,
                status = status,
                totalPages = totalPages,
                pagesRead = pagesRead,
                notes = notes
            )
            currentList.add(0, newBook)
        }
        _books.value = currentList
    }

    fun deleteBook(bookId: String) {
        _books.value = _books.value.filter { it.id != bookId }
    }

    fun updateReadingProgress(bookId: String, pagesRead: Int, status: String) {
        _books.value = _books.value.map { book ->
            if (book.id == bookId) {
                val newStatus = if (pagesRead >= book.totalPages && book.totalPages > 0) "Completed" else status
                book.copy(pagesRead = pagesRead, status = newStatus)
            } else {
                book
            }
        }
    }

    fun resetToSampleData() {
        _books.value = getInitialSampleBooks()
    }

    fun clearAllBooks() {
        _books.value = emptyList()
    }

    private fun getInitialSampleBooks(): List<Book> {
        return listOf(
            Book(
                id = "1",
                title = "The Hobbit",
                author = "J.R.R. Tolkien",
                genre = "Fantasy",
                colorHex = 0xFF2E7D32,
                rating = 4.8f,
                status = "Reading",
                totalPages = 310,
                pagesRead = 185,
                notes = "Fascinating journey through Middle-earth.",
                isFavorite = true
            ),
            Book(
                id = "2",
                title = "1984",
                author = "George Orwell",
                genre = "Fiction",
                colorHex = 0xFFC62828,
                rating = 4.7f,
                status = "Completed",
                totalPages = 328,
                pagesRead = 328,
                notes = "A timeless dystopian masterpiece.",
                isFavorite = true
            ),
            Book(
                id = "3",
                title = "Atomic Habits",
                author = "James Clear",
                genre = "Self-Help",
                colorHex = 0xFF1565C0,
                rating = 4.9f,
                status = "Reading",
                totalPages = 320,
                pagesRead = 120,
                notes = "Small changes yield big results.",
                isFavorite = false
            ),
            Book(
                id = "4",
                title = "Dune",
                author = "Frank Herbert",
                genre = "Sci-Fi",
                colorHex = 0xFFEF6C00,
                rating = 4.6f,
                status = "Want to Read",
                totalPages = 688,
                pagesRead = 0,
                notes = "Looking forward to starting this sci-fi epic.",
                isFavorite = false
            ),
            Book(
                id = "5",
                title = "Clean Code",
                author = "Robert C. Martin",
                genre = "Technology",
                colorHex = 0xFF6A1B9A,
                rating = 4.5f,
                status = "Completed",
                totalPages = 464,
                pagesRead = 464,
                notes = "Essential read for software engineering.",
                isFavorite = true
            )
        )
    }
}
