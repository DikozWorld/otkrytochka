package ru.oreluniver.otkrytochka.data.db

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/** Версия 2: у открытки появился рисунок. Уже сохранённые открытки при обновлении не теряются. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE postcards ADD COLUMN drawing TEXT NOT NULL DEFAULT '[]'")
    }
}
