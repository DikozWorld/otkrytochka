package ru.oreluniver.otkrytochka.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.OtkrytochkaApp
import ru.oreluniver.otkrytochka.data.db.AppDatabase
import ru.oreluniver.otkrytochka.data.db.CrudDao
import ru.oreluniver.otkrytochka.data.model.Identifiable

/** Список записей и действия с ними. Одинаков для открыток, наклеек, шаблонов и праздников. */
class CrudViewModel<T : Identifiable>(private val dao: CrudDao<T>) : ViewModel() {

    /** null означает, что база ещё не ответила. */
    val items: StateFlow<List<T>?> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    suspend fun getById(id: Long): T? = dao.getById(id)

    suspend fun save(item: T) {
        if (item.id == 0L) dao.insert(item) else dao.update(item)
    }

    fun delete(item: T) {
        viewModelScope.launch { dao.delete(item) }
    }

    /** Возвращает удалённую запись с прежним id. */
    fun restore(item: T) {
        viewModelScope.launch { dao.insert(item) }
    }

    companion object {
        fun <T : Identifiable> factory(dao: (AppDatabase) -> CrudDao<T>): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val app = this[APPLICATION_KEY] as OtkrytochkaApp
                    CrudViewModel(dao(app.database))
                }
            }
    }
}
