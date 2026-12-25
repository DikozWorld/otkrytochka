package ru.oreluniver.otkrytochka.ui.send

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.OtkrytochkaApp
import ru.oreluniver.otkrytochka.data.db.AppDatabase
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.ui.common.ARG_ID

data class SendUiState(val postcard: Postcard, val stickers: List<Sticker>)

/** Загружает из базы открытку, которую собираются отправить. */
class SendViewModel(savedStateHandle: SavedStateHandle, database: AppDatabase) : ViewModel() {

    private val _state = MutableStateFlow<SendUiState?>(null)

    /** null, пока открытка не загрузилась. */
    val state: StateFlow<SendUiState?> = _state.asStateFlow()

    init {
        val id: Long = savedStateHandle[ARG_ID] ?: 0L
        viewModelScope.launch {
            val postcard = database.postcardDao().getById(id) ?: return@launch
            val stickers = database.stickerDao().observeAll().first()
            _state.value = SendUiState(postcard, stickers.filter { it.id in postcard.stickerIds })
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as OtkrytochkaApp
                SendViewModel(createSavedStateHandle(), app.database)
            }
        }
    }
}
