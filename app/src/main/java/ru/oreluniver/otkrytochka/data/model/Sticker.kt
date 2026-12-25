package ru.oreluniver.otkrytochka.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Наклейка для украшения открытки. */
@Entity(tableName = "stickers")
data class Sticker(
    @PrimaryKey(autoGenerate = true) override val id: Long = 0,
    val name: String,
    val imageUrl: String,
    val category: String
) : Identifiable
