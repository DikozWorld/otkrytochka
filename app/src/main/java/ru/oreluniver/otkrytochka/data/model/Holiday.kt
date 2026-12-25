package ru.oreluniver.otkrytochka.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** Праздник, о котором нужно напомнить заранее. */
@Entity(tableName = "holidays")
data class Holiday(
    @PrimaryKey(autoGenerate = true) override val id: Long = 0,
    val name: String,
    val date: LocalDate,
    val remindDaysBefore: Int = 1
) : Identifiable
