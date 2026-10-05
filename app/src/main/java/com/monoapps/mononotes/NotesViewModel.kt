package com.monoapps.mononotes

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.monoapps.mononotes.data.Note
import com.monoapps.mononotes.data.NotesStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val store = NotesStore(application)

    var notes by mutableStateOf<List<Note>>(emptyList())
        private set

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = store.load().sortedByDescending { it.updatedAt }
            launch(Dispatchers.Main) { notes = loaded }
        }
    }

    fun note(id: Long): Note? = notes.find { it.id == id }

    fun newNoteId(): Long = (notes.maxOfOrNull { it.id } ?: 0) + 1

    /** Insert or update; empty notes are dropped instead of saved. */
    fun upsert(note: Note) {
        val others = notes.filter { it.id != note.id }
        notes = if (note.isEmpty) others
        else (others + note.copy(updatedAt = System.currentTimeMillis()))
            .sortedByDescending { it.updatedAt }
        persist()
    }

    fun delete(id: Long) {
        notes = notes.filter { it.id != id }
        persist()
    }

    private fun persist() {
        // Synchronous on purpose: the file is tiny, and an async write could
        // be cancelled if the app is closed right after saving, losing notes.
        store.save(notes)
    }
}
