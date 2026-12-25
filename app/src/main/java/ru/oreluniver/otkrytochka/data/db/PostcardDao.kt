package ru.oreluniver.otkrytochka.data.db

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ru.oreluniver.otkrytochka.data.model.Postcard

@Dao
interface PostcardDao : CrudDao<Postcard> {

    @Query("SELECT * FROM postcards ORDER BY createdAt DESC")
    override fun observeAll(): Flow<List<Postcard>>

    @Query("SELECT * FROM postcards WHERE id = :id")
    override suspend fun getById(id: Long): Postcard?
}
