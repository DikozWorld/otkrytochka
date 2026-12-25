package ru.oreluniver.otkrytochka.data.db

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ru.oreluniver.otkrytochka.data.model.Holiday

@Dao
interface HolidayDao : CrudDao<Holiday> {

    @Query("SELECT * FROM holidays ORDER BY date")
    override fun observeAll(): Flow<List<Holiday>>

    @Query("SELECT * FROM holidays WHERE id = :id")
    override suspend fun getById(id: Long): Holiday?
}
