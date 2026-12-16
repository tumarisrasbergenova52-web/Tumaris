package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.myapplication.data.model.Book

val availableColors = listOf(
    0xFF1565C0, // Blue
    0xFF2E7D32, // Green
    0xFFC62828, // Red
    0xFFEF6C00, // Orange
    0xFF6A1B9A, // Purple
    0xFF00838F  // Teal
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBookDialog(
    bookToEdit: Book?,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    var title by remember { mutableStateOf(bookToEdit?.title ?: "") }
    var author by remember { mutableStateOf(bookToEdit?.author ?: "") }
    var genre by remember { mutableStateOf(bookToEdit?.genre ?: "Fiction") }
    var colorHex by remember { mutableStateOf(bookToEdit?.colorHex ?: availableColors.first()) }
    var ratingText by remember { mutableStateOf(bookToEdit?.rating?.toString() ?: "4.5") }
    var status by remember { mutableStateOf(bookToEdit?.status ?: "Want to Read") }
    var totalPagesText by remember { mutableStateOf(bookToEdit?.totalPages?.toString() ?: "300") }
    var pagesReadText by remember { mutableStateOf(bookToEdit?.pagesRead?.toString() ?: "0") }
    var notes by remember { mutableStateOf(bookToEdit?.notes ?: "") }

    var titleError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (bookToEdit == null) "Add New Book" else "Edit Book",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = false
                    },
                    label = { Text("Book Title*") },
                    isError = titleError,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Author") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Genre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Cover Color", style = MaterialTheme.typography.labelLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    availableColors.forEach { colorVal ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(colorVal))
                                .clickable { colorHex = colorVal }
                        ) {
                            if (colorHex == colorVal) {
                                Surface(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .align(Alignment.Center),
                                    shape = CircleShape,
                                    color = Color.White
                                ) {}
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = totalPagesText,
                        onValueChange = { totalPagesText = it },
                        label = { Text("Total Pages") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pagesReadText,
                        onValueChange = { pagesReadText = it },
                        label = { Text("Pages Read") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ratingText,
                        onValueChange = { ratingText = it },
                        label = { Text("Rating (0 - 5)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = status,
                        onValueChange = { status = it },
                        label = { Text("Status") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                titleError = true
                                return@Button
                            }
                            val rating = ratingText.toFloatOrNull()?.coerceIn(0f, 5f) ?: 4.0f
                            val totalPages = totalPagesText.toIntOrNull()?.coerceAtLeast(1) ?: 100
                            val pagesRead = pagesReadText.toIntOrNull()?.coerceIn(0, totalPages) ?: 0
                            onSave(
                                bookToEdit?.id,
                                title.trim(),
                                author.trim().ifEmpty { "Unknown Author" },
                                genre.trim().ifEmpty { "General" },
                                colorHex,
                                rating,
                                status.trim().ifEmpty { "Want to Read" },
                                totalPages,
                                pagesRead,
                                notes.trim()
                            )
                        }
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
