package com.monoapps.mononotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.monoapps.mononotes.data.Note
import com.monoapps.mononotes.ui.EditorScreen
import com.monoapps.mononotes.ui.ListScreen
import com.monoapps.mononotes.ui.systemTypography
import com.mudita.mmd.ThemeMMD

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ThemeMMD(typography = systemTypography) { App() } }
    }
}

@Composable
private fun App() {
    val viewModel: NotesViewModel = viewModel()
    var editing by remember { mutableStateOf<Note?>(null) }

    val note = editing
    if (note == null) {
        ListScreen(
            notes = viewModel.notes,
            onOpen = { id -> viewModel.note(id)?.let { editing = it } },
            onAdd = { editing = Note(id = viewModel.newNoteId()) },
            onDelete = { viewModel.delete(it) },
        )
    } else {
        EditorScreen(
            initial = note,
            onSave = { edited ->
                viewModel.upsert(edited)
                editing = null
            },
            onDelete = {
                viewModel.delete(note.id)
                editing = null
            },
        )
    }
}
