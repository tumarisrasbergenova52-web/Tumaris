package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.repository.BookRepository

class BookApplication : Application() {
    val repository: BookRepository by lazy {
        BookRepository()
    }
}
