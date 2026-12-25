package ru.oreluniver.otkrytochka.data.db

import androidx.room.Dao
import androidx.room.Query
import java.time.LocalDateTime
import kotlinx.coroutines.flow.Flow
import ru.oreluniver.otkrytochka.data.model.Postcard

@Dao
interface PostcardDao : CrudDao<Postcard> {

    @Query("SELECT * FROM postcards ORDER BY createdAt DESC")
    override fun observeAll(): Flow<List<Postcard>>

    @Query("SELECT * FROM postcards WHERE id = :id")
    override suspend fun getById(id: Long): Postcard?

    @Query("UPDATE postcards SET isSent = 1, sentAt = :time WHERE id = :id")
    suspend fun markSent(id: Long, time: LocalDateTime)
}
