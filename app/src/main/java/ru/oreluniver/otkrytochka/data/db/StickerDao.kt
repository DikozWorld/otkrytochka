package ru.oreluniver.otkrytochka.data.db

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ru.oreluniver.otkrytochka.data.model.Sticker

@Dao
interface StickerDao : CrudDao<Sticker> {

    @Query("SELECT * FROM stickers ORDER BY category, name")
    override fun observeAll(): Flow<List<Sticker>>

    @Query("SELECT * FROM stickers WHERE id = :id")
    override suspend fun getById(id: Long): Sticker?
}
