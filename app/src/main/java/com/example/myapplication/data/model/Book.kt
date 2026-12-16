package com.example.myapplication.data.model

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val colorHex: Long = 0xFF3F51B5,
    val rating: Float = 0f,
    val status: String = "Want to Read",
    val totalPages: Int = 100,
    val pagesRead: Int = 0,
    val notes: String = "",
    val isFavorite: Boolean = false
) {
    val progress: Float
        get() = if (totalPages > 0) (pagesRead.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f) else 0f
}
