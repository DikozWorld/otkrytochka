package ru.oreluniver.otkrytochka.ui.editor

import androidx.annotation.ColorRes
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ru.oreluniver.otkrytochka.R

/** Всё, что нужно экрану редактора для отрисовки. */
data class EditorUiState(
    val text: String = "",
    @param:ColorRes val background: Int = R.color.postcard_pink
)

/** Хранит черновик открытки. Переживает поворот экрана, в отличие от фрагмента. */
class EditorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    fun onTextChanged(text: String) {
        _uiState.update { it.copy(text = text) }
    }

    fun onBackgroundSelected(@ColorRes background: Int) {
        _uiState.update { it.copy(background = background) }
    }
}
