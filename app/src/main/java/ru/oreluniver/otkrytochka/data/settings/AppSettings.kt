package ru.oreluniver.otkrytochka.data.settings

import android.content.Context
import androidx.core.content.edit

/** Настройки пользователя. Хранятся в SharedPreferences и не теряются при перезапуске. */
class AppSettings(context: Context) {

    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var remindersEnabled: Boolean
        get() = preferences.getBoolean(KEY_REMINDERS, true)
        set(value) = preferences.edit { putBoolean(KEY_REMINDERS, value) }

    var largeText: Boolean
        get() = preferences.getBoolean(KEY_LARGE_TEXT, false)
        set(value) = preferences.edit { putBoolean(KEY_LARGE_TEXT, value) }

    private companion object {
        const val KEY_REMINDERS = "reminders_enabled"
        const val KEY_LARGE_TEXT = "large_text"
    }
}
