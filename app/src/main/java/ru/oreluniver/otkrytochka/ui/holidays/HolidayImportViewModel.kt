package ru.oreluniver.otkrytochka.ui.holidays

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.oreluniver.otkrytochka.OtkrytochkaApp
import ru.oreluniver.otkrytochka.data.db.HolidayDao
import ru.oreluniver.otkrytochka.data.model.Holiday
import ru.oreluniver.otkrytochka.data.model.isSameDay
import ru.oreluniver.otkrytochka.data.network.HolidayApi
import ru.oreluniver.otkrytochka.data.network.LoadState
import ru.oreluniver.otkrytochka.data.network.load
import ru.oreluniver.otkrytochka.data.network.toHolidays

/** Праздник с сервера и отметка, есть ли он уже в нашем списке. */
data class ImportItem(val holiday: Holiday, val isAdded: Boolean)

/** Соединяет два источника: праздники из сети и праздники из базы. */
class HolidayImportViewModel(
    private val api: HolidayApi,
    private val dao: HolidayDao
) : ViewModel() {

    private val loaded = MutableStateFlow<LoadState<List<Holiday>>>(LoadState.Loading)
    private val saving = Mutex()

    val state: Flow<LoadState<List<ImportItem>>> =
        combine(loaded, dao.observeAll()) { state, saved ->
            when (state) {
                is LoadState.Loading -> state
                is LoadState.Error -> state
                is LoadState.Content -> LoadState.Content(
                    state.data.map { holiday -> ImportItem(holiday, saved.any(holiday::isSameDay)) }
                )
            }
        }

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            loaded.value = LoadState.Loading
            loaded.value = load { api.nextHolidays().toHolidays() }
        }
    }

    fun add(holidays: List<Holiday>) {
        viewModelScope.launch {
            // Mutex: второе быстрое нажатие подождёт первое и не создаст повторов
            saving.withLock {
                val saved = dao.observeAll().first()
                dao.insertAll(holidays.filter { holiday -> saved.none(holiday::isSameDay) })
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as OtkrytochkaApp
                HolidayImportViewModel(app.holidayApi, app.database.holidayDao())
            }
        }
    }
}
