package ru.oreluniver.otkrytochka.data.db

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Операции CRUD, одинаковые для всех таблиц. Запросы @Query у каждой таблицы свои. */
interface CrudDao<T> {

    /** Read: Flow сам присылает новый список после каждого изменения таблицы. */
    fun observeAll(): Flow<List<T>>

    suspend fun getById(id: Long): T?

    /** Create: возвращает id новой записи. */
    @Insert
    suspend fun insert(item: T): Long

    @Insert
    suspend fun insertAll(items: List<T>)

    @Update
    suspend fun update(item: T)

    @Delete
    suspend fun delete(item: T)
}
