package ru.oreluniver.otkrytochka.data.settings

import android.content.Context
import androidx.core.content.edit
import java.time.LocalDate

/** Настройки пользователя. Хранятся в SharedPreferences и не теряются при перезапуске. */
class AppSettings(context: Context) {

    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var remindersEnabled: Boolean
        get() = preferences.getBoolean(KEY_REMINDERS, true)
        set(value) = preferences.edit { putBoolean(KEY_REMINDERS, value) }

    var largeText: Boolean
        get() = preferences.getBoolean(KEY_LARGE_TEXT, false)
        set(value) = preferences.edit { putBoolean(KEY_LARGE_TEXT, value) }

    /** Спрашивали ли уже разрешение на уведомления. */
    var permissionAsked: Boolean
        get() = preferences.getBoolean(KEY_PERMISSION_ASKED, false)
        set(value) = preferences.edit { putBoolean(KEY_PERMISSION_ASKED, value) }

    /** Чтобы не напоминать об одном празднике дважды, запоминаем дату, о которой уже напомнили. */
    fun wasReminded(holidayId: Long, date: LocalDate): Boolean =
        preferences.getString(KEY_REMINDED + holidayId, null) == date.toString()

    fun markReminded(holidayId: Long, date: LocalDate) =
        preferences.edit { putString(KEY_REMINDED + holidayId, date.toString()) }

    private companion object {
        const val KEY_REMINDERS = "reminders_enabled"
        const val KEY_LARGE_TEXT = "large_text"
        const val KEY_PERMISSION_ASKED = "permission_asked"
        const val KEY_REMINDED = "reminded_"
    }
}
