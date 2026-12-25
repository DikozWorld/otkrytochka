package ru.oreluniver.otkrytochka.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Заготовка открытки: готовый текст и фон. */
@Entity(tableName = "templates")
data class Template(
    @PrimaryKey(autoGenerate = true) override val id: Long = 0,
    val name: String,
    /** Адрес картинки-превью. Если его нет, вместо превью показывается цвет фона. */
    val previewUrl: String? = null,
    val defaultText: String,
    val background: PostcardBackground
) : Identifiable
