package ru.oreluniver.otkrytochka.data.db

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.serialization.json.Json
import ru.oreluniver.otkrytochka.data.model.Stroke

/** SQLite не умеет хранить даты и списки, поэтому превращаем их в строки и обратно. */
class Converters {

    @TypeConverter
    fun dateToString(value: LocalDate): String = value.toString()

    @TypeConverter
    fun stringToDate(value: String): LocalDate = LocalDate.parse(value)

    @TypeConverter
    fun dateTimeToString(value: LocalDateTime?): String? = value?.toString()

    @TypeConverter
    fun stringToDateTime(value: String?): LocalDateTime? = value?.let(LocalDateTime::parse)

    @TypeConverter
    fun idsToString(value: List<Long>): String = value.joinToString(",")

    @TypeConverter
    fun stringToIds(value: String): List<Long> =
        value.split(",").filter { it.isNotEmpty() }.map { it.toLong() }

    @TypeConverter
    fun drawingToString(value: List<Stroke>): String = Json.encodeToString(value)

    @TypeConverter
    fun stringToDrawing(value: String): List<Stroke> = Json.decodeFromString(value)
}
