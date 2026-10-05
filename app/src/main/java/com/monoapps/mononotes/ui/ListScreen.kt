@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.monoapps.mononotes.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoapps.mononotes.data.Note
import com.mudita.mmd.components.bottom_sheet.ModalBottomSheetMMD
import com.mudita.mmd.components.bottom_sheet.rememberModalBottomSheetMMDState
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD

@Composable
fun ListScreen(
    notes: List<Note>,
    onOpen: (Long) -> Unit,
    onAdd: () -> Unit,
    onDelete: (Long) -> Unit,
) {
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Note?>(null) }

    val shown = if (!searching || query.isBlank()) notes
    else notes.filter {
        it.title.contains(query.trim(), ignoreCase = true) ||
            it.body.contains(query.trim(), ignoreCase = true)
    }

    Scaffold(
        topBar = {
            if (searching) {
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(Unit) { focusRequester.requestFocus() }
                TopAppBarMMD(
                    navigationIcon = {
                        IconButton(onClick = { searching = false; query = "" }) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Stop searching",
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    },
                    title = {
                        Box {
                            if (query.isEmpty()) {
                                TextMMD("Search notes", fontSize = 24.sp, color = Color.Gray)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                ),
                                cursorBrush = SolidColor(Color.Black),
                                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                            )
                        }
                    },
                )
            } else {
                TopAppBarMMD(
                    title = { TextMMD("Notes", fontSize = 26.sp, fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { searching = true }) {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = "Search notes",
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (shown.isEmpty()) {
                TextMMD(
                    if (notes.isEmpty()) "No notes yet…" else "Nothing found…",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else {
                LazyColumnMMD(modifier = Modifier.fillMaxSize()) {
                    items(shown, key = { it.id }) { note ->
                        NoteRow(note, onOpen, onLongPress = { pendingDelete = note })
                    }
                }
            }
            OutlinedFab(
                onClick = onAdd,
                contentDescription = "New note",
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 36.dp, bottom = 28.dp),
            )
        }
    }

    pendingDelete?.let { note ->
        ModalBottomSheetMMD(
            onDismissRequest = { pendingDelete = null },
            sheetState = rememberModalBottomSheetMMDState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TextMMD(
                    "Delete \"${note.title.ifBlank { "Untitled" }}\"?",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedButtonMMD(
                    onClick = {
                        onDelete(note.id)
                        pendingDelete = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextMMD("Delete", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButtonMMD(
                    onClick = { pendingDelete = null },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextMMD("Cancel", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteRow(note: Note, onOpen: (Long) -> Unit, onLongPress: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onOpen(note.id) },
                onLongClick = onLongPress,
            ),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            TextMMD(
                note.title.ifBlank { "Untitled" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            val preview = if (note.isChecklist) {
                val items = note.items
                "${items.count { it.checked }}/${items.size} done"
            } else {
                note.body.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
            }
            if (preview.isNotBlank()) {
                TextMMD(preview, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        DashedDivider(modifier = Modifier.padding(horizontal = 20.dp))
    }
}
