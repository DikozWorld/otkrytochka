package ru.oreluniver.otkrytochka.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/** Открытка, которую создал пользователь. */
@Entity(tableName = "postcards")
data class Postcard(
    @PrimaryKey(autoGenerate = true) override val id: Long = 0,
    val title: String = "",
    val text: String = "",
    val background: PostcardBackground = PostcardBackground.PINK,
    /** Фоновое изображение, если оно выбрано вместо цвета. */
    val backgroundImageUri: String? = null,
    val stickerIds: List<Long> = emptyList(),
    val photoUri: String? = null,
    /** Рисунок поверх открытки. */
    val drawing: List<Stroke> = emptyList(),
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val isSent: Boolean = false,
    val sentAt: LocalDateTime? = null
) : Identifiable
