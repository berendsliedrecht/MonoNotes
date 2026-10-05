package com.monoapps.mononotes.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ChecklistItem(val checked: Boolean, val text: String)

data class Note(
    val id: Long,
    val title: String = "",
    val body: String = "",
    val isChecklist: Boolean = false,
    val updatedAt: Long = 0,
) {
    /** Checklist items parsed from the body ("[x] " / "[ ] " line prefixes). */
    val items: List<ChecklistItem>
        get() = body.lines().filter { it.isNotBlank() }.map { line ->
            when {
                line.startsWith("[x] ") -> ChecklistItem(true, line.removePrefix("[x] "))
                line.startsWith("[ ] ") -> ChecklistItem(false, line.removePrefix("[ ] "))
                else -> ChecklistItem(false, line)
            }
        }

    val isEmpty: Boolean get() = title.isBlank() && body.isBlank()
}

fun encodeItems(items: List<ChecklistItem>): String =
    items.filter { it.text.isNotBlank() }
        .joinToString("\n") { (if (it.checked) "[x] " else "[ ] ") + it.text }

/** All notes in one JSON file in app-private storage. */
class NotesStore(context: Context) {

    private val file = File(context.filesDir, "notes.json")

    fun load(): List<Note> {
        if (!file.exists()) return emptyList()
        return runCatching {
            val array = JSONArray(file.readText())
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                Note(
                    id = o.getLong("id"),
                    title = o.optString("title"),
                    body = o.optString("body"),
                    isChecklist = o.optBoolean("checklist"),
                    updatedAt = o.optLong("updatedAt"),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun save(notes: List<Note>) {
        val array = JSONArray()
        notes.forEach { n ->
            array.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("body", n.body)
                    .put("checklist", n.isChecklist)
                    .put("updatedAt", n.updatedAt)
            )
        }
        val tmp = File(file.parentFile, "notes.json.tmp")
        tmp.writeText(array.toString())
        tmp.renameTo(file)
    }
}
