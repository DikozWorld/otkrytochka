package ru.oreluniver.otkrytochka.data.db

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import ru.oreluniver.otkrytochka.data.model.Template

@Dao
interface TemplateDao : CrudDao<Template> {

    @Query("SELECT * FROM templates ORDER BY name")
    override fun observeAll(): Flow<List<Template>>

    @Query("SELECT * FROM templates WHERE id = :id")
    override suspend fun getById(id: Long): Template?
}
