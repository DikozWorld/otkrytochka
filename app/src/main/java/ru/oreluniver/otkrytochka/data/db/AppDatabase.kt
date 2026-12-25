package ru.oreluniver.otkrytochka.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ru.oreluniver.otkrytochka.data.model.Holiday
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.data.model.Template

@Database(
    entities = [Postcard::class, Sticker::class, Template::class, Holiday::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postcardDao(): PostcardDao
    abstract fun stickerDao(): StickerDao
    abstract fun templateDao(): TemplateDao
    abstract fun holidayDao(): HolidayDao
}
