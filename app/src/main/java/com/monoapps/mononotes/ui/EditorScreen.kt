@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.monoapps.mononotes.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monoapps.mononotes.data.ChecklistItem
import com.monoapps.mononotes.data.Note
import com.monoapps.mononotes.data.encodeItems
import com.mudita.mmd.components.checkbox.CheckboxMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD

@Composable
fun EditorScreen(
    initial: Note,
    onSave: (Note) -> Unit,
    onDelete: () -> Unit,
) {
    var title by remember { mutableStateOf(initial.title) }
    var isChecklist by remember { mutableStateOf(initial.isChecklist) }
    var bodyText by remember { mutableStateOf(if (initial.isChecklist) "" else initial.body) }
    val items = remember { initial.items.toMutableStateList() }
    var addText by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf(false) }

    fun currentNote(): Note {
        val allItems = items + ChecklistItem(false, addText)
        return initial.copy(
            title = title,
            isChecklist = isChecklist,
            body = if (isChecklist) encodeItems(allItems) else bodyText,
        )
    }

    fun saveAndClose() = onSave(currentNote())
    BackHandler { saveAndClose() }

    Scaffold(
        topBar = {
            TopAppBarMMD(
                navigationIcon = {
                    IconButton(onClick = ::saveAndClose) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                },
                title = {
                    Box {
                        if (title.isEmpty()) {
                            TextMMD("Title", fontSize = 24.sp, color = Color.Gray)
                        }
                        BasicTextField(
                            value = title,
                            onValueChange = { title = it },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                            ),
                            cursorBrush = SolidColor(Color.Black),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (isChecklist) {
                            // Checklist -> text: keep item texts as lines.
                            bodyText = (items + ChecklistItem(false, addText))
                                .filter { it.text.isNotBlank() }
                                .joinToString("\n") { it.text }
                            addText = ""
                            isChecklist = false
                        } else {
                            // Text -> checklist: each line becomes an item.
                            items.clear()
                            items.addAll(
                                bodyText.lines().filter { it.isNotBlank() }
                                    .map { ChecklistItem(false, it) }
                            )
                            isChecklist = true
                        }
                    }) {
                        Icon(
                            if (isChecklist) Icons.AutoMirrored.Outlined.Notes
                            else Icons.Outlined.Checklist,
                            contentDescription = if (isChecklist) "Turn into text note"
                            else "Turn into checklist",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "Delete note",
                            modifier = Modifier.size(32.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (confirmDelete) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(padding).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(60.dp))
                TextMMD("Delete this note?", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                TextMMD("This cannot be undone.", fontSize = 20.sp)
                Spacer(modifier = Modifier.height(40.dp))
                OutlinedButtonMMD(onClick = onDelete) {
                    TextMMD("Delete", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButtonMMD(onClick = { confirmDelete = false }) {
                    TextMMD("Cancel", fontSize = 20.sp)
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            if (isChecklist) {
                items.forEachIndexed { index, item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CheckboxMMD(
                            checked = item.checked,
                            onCheckedChange = { items[index] = item.copy(checked = it) },
                        )
                        BasicTextField(
                            value = item.text,
                            onValueChange = { items[index] = item.copy(text = it) },
                            textStyle = itemStyle(item.checked),
                            cursorBrush = SolidColor(Color.Black),
                            modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                        )
                        IconButton(onClick = { items.removeAt(index) }) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = "Remove item",
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    DashedDivider()
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CheckboxMMD(checked = false, onCheckedChange = {}, enabled = false)
                    Box(modifier = Modifier.weight(1f).padding(vertical = 10.dp)) {
                        if (addText.isEmpty()) {
                            TextMMD("Add item", fontSize = 20.sp, color = Color.Gray)
                        }
                        BasicTextField(
                            value = addText,
                            onValueChange = { addText = it },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                if (addText.isNotBlank()) {
                                    items.add(ChecklistItem(false, addText.trim()))
                                    addText = ""
                                }
                            }),
                            textStyle = itemStyle(false),
                            cursorBrush = SolidColor(Color.Black),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (bodyText.isEmpty()) {
                        TextMMD("Write something…", fontSize = 20.sp, color = Color.Gray)
                    }
                    BasicTextField(
                        value = bodyText,
                        onValueChange = { bodyText = it },
                        textStyle = itemStyle(false),
                        cursorBrush = SolidColor(Color.Black),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

private fun itemStyle(checked: Boolean): TextStyle = TextStyle(
    fontSize = 20.sp,
    color = Color.Black,
    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
)
