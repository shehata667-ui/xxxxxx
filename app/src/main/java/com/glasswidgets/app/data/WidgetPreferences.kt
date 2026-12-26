package com.glasswidgets.app.data

import android.content.Context
import android.content.SharedPreferences

enum class GlassStyle(val key: String) {
    FROST_LIGHT("frost_light"),
    OBSIDIAN_DARK("obsidian_dark")
}

enum class AppLanguage(val code: String) {
    ARABIC("ar"),
    ENGLISH("en")
}

data class WidgetSettings(
    val language: AppLanguage = AppLanguage.ARABIC,
    val glassStyle: GlassStyle = GlassStyle.OBSIDIAN_DARK,
    val city: String = "Cairo",
    val use24HourFormat: Boolean = false,
    val quickNoteTitle: String = "أهداف اليوم",
    val quickNoteItems: List<NoteTask> = listOf(
        NoteTask("قراءة ورد القرآن اليومي", false),
        NoteTask("إنهاء مهام العمل الأساسية", false),
        NoteTask("شرب 2 لتر ماء", true)
    )
)

data class NoteTask(
    val text: String,
    val done: Boolean
)

class WidgetPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("glass_widgets_prefs", Context.MODE_PRIVATE)

    fun load(): WidgetSettings {
        val langCode = prefs.getString(KEY_LANGUAGE, AppLanguage.ARABIC.code)
        val styleKey = prefs.getString(KEY_GLASS_STYLE, GlassStyle.OBSIDIAN_DARK.key)
        val city = prefs.getString(KEY_CITY, "Cairo") ?: "Cairo"
        val use24h = prefs.getBoolean(KEY_USE_24H, false)
        val defaultTitle = if (langCode == AppLanguage.ARABIC.code) "أهداف اليوم" else "Today's Focus"
        val noteTitle = prefs.getString(KEY_NOTE_TITLE, defaultTitle) ?: defaultTitle

        val rawTasks = prefs.getString(KEY_NOTE_TASKS, null)
        val tasks = if (rawTasks != null) {
            rawTasks.split(";;").mapNotNull { entry ->
                val parts = entry.split("|", limit = 2)
                if (parts.size == 2) NoteTask(parts[1], parts[0] == "1") else null
            }
        } else {
            if (langCode == AppLanguage.ARABIC.code) {
                listOf(
                    NoteTask("قراءة ورد القرآن اليومي", false),
                    NoteTask("إنهاء مهام العمل الأساسية", false),
                    NoteTask("شرب 2 لتر ماء", true)
                )
            } else {
                listOf(
                    NoteTask("Morning deep work block", false),
                    NoteTask("Review daily priorities", false),
                    NoteTask("Hydrate & stretch", true)
                )
            }
        }

        return WidgetSettings(
            language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ARABIC,
            glassStyle = GlassStyle.entries.firstOrNull { it.key == styleKey } ?: GlassStyle.OBSIDIAN_DARK,
            city = city,
            use24HourFormat = use24h,
            quickNoteTitle = noteTitle,
            quickNoteItems = tasks
        )
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun saveGlassStyle(style: GlassStyle) {
        prefs.edit().putString(KEY_GLASS_STYLE, style.key).apply()
    }

    fun saveCity(city: String) {
        prefs.edit().putString(KEY_CITY, city).apply()
    }

    fun saveUse24Hour(use24h: Boolean) {
        prefs.edit().putBoolean(KEY_USE_24H, use24h).apply()
    }

    fun saveNoteTitle(title: String) {
        prefs.edit().putString(KEY_NOTE_TITLE, title).apply()
    }

    fun saveNoteTasks(tasks: List<NoteTask>) {
        val serialized = tasks.joinToString(";;") { task ->
            val flag = if (task.done) "1" else "0"
            "$flag|${task.text.replace("|", " ").replace(";;", " ")}"
        }
        prefs.edit().putString(KEY_NOTE_TASKS, serialized).apply()
    }

    fun toggleTaskAt(index: Int): List<NoteTask> {
        val current = load().quickNoteItems.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(done = !current[index].done)
            saveNoteTasks(current)
        }
        return current
    }

    companion object {
        private const val KEY_LANGUAGE = "language"
        private const val KEY_GLASS_STYLE = "glass_style"
        private const val KEY_CITY = "city"
        private const val KEY_USE_24H = "use_24h"
        private const val KEY_NOTE_TITLE = "note_title"
        private const val KEY_NOTE_TASKS = "note_tasks"
    }
}
