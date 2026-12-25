package ru.oreluniver.otkrytochka.ui.editor

import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.OtkrytochkaApp
import ru.oreluniver.otkrytochka.data.db.AppDatabase
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.data.model.PostcardBackground
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.data.model.Stroke
import ru.oreluniver.otkrytochka.data.model.Template
import ru.oreluniver.otkrytochka.data.photo.PhotoStorage
import ru.oreluniver.otkrytochka.ui.common.ARG_ID

/** Хранит черновик открытки. Переживает поворот экрана, в отличие от фрагмента. */
class EditorViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val database: AppDatabase,
    private val photoStorage: PhotoStorage
) : ViewModel() {

    /** Открытка, которую редактируем. У новой id = 0, пока её не сохранили. */
    private val _draft = MutableStateFlow(Postcard())
    val draft: StateFlow<Postcard> = _draft.asStateFlow()

    private val _isDrawing = MutableStateFlow(false)

    /** Включён ли режим рисования. */
    val isDrawing: StateFlow<Boolean> = _isDrawing.asStateFlow()

    fun toggleDrawing() = _isDrawing.update { !it }

    /** Наклейки, выбранные для этой открытки. */
    val selectedStickers: Flow<List<Sticker>> =
        combine(_draft, database.stickerDao().observeAll()) { postcard, stickers ->
            stickers.filter { it.id in postcard.stickerIds }
        }.distinctUntilChanged() // чтобы наклейки не перерисовывались на каждую букву текста

    init {
        val id: Long = savedStateHandle[ARG_ID] ?: 0L
        if (id != 0L) {
            viewModelScope.launch {
                database.postcardDao().getById(id)?.let { _draft.value = it }
            }
        }
    }

    fun onTitleChanged(title: String) = _draft.update { it.copy(title = title) }

    fun onTextChanged(text: String) = _draft.update { it.copy(text = text) }

    fun onBackgroundSelected(background: PostcardBackground) =
        _draft.update { it.copy(background = background) }

    fun onStickersSelected(ids: List<Long>) = _draft.update { it.copy(stickerIds = ids) }

    fun onTemplateSelected(template: Template) =
        _draft.update { it.copy(text = template.defaultText, background = template.background) }

    /** Уже написанный текст не стираем, а дописываем поздравление после него. */
    fun onGreetingSelected(greeting: String) = _draft.update {
        it.copy(text = if (it.text.isBlank()) greeting else it.text.trimEnd() + "\n" + greeting)
    }

    /** Куда пойдёт картинка из галереи: на фон или отдельным фото. */
    var isPickingBackground: Boolean
        get() = savedStateHandle[KEY_PICKING_BACKGROUND] ?: false
        set(value) {
            savedStateHandle[KEY_PICKING_BACKGROUND] = value
        }

    /** Возвращает false, если картинку не удалось прочитать. */
    suspend fun addImage(source: Uri): Boolean {
        val toBackground = isPickingBackground
        val copy = photoStorage.copy(source) ?: return false
        _draft.update {
            if (toBackground) it.copy(backgroundImageUri = copy) else it.copy(photoUri = copy)
        }
        return true
    }

    /**
     * Готовит файл для снимка. Адрес запоминаем в SavedStateHandle: пока открыта камера,
     * система может выгрузить наше приложение из памяти.
     */
    fun prepareCameraPhoto(): Uri {
        val file = photoStorage.createFile()
        savedStateHandle[KEY_CAMERA_PHOTO] = file.toUri().toString()
        return photoStorage.cameraUri(file)
    }

    fun onCameraPhotoTaken() {
        val photo: String = savedStateHandle[KEY_CAMERA_PHOTO] ?: return
        _draft.update { it.copy(photoUri = photo) }
    }

    fun onBackgroundImageRemoved() = _draft.update { it.copy(backgroundImageUri = null) }

    fun onStrokeDrawn(stroke: Stroke) = _draft.update { it.copy(drawing = it.drawing + stroke) }

    fun undoStroke() = _draft.update { it.copy(drawing = it.drawing.dropLast(1)) }

    fun clearDrawing() = _draft.update { it.copy(drawing = emptyList()) }

    fun onPhotoRemoved() = _draft.update { it.copy(photoUri = null) }

    suspend fun allStickers(): List<Sticker> = database.stickerDao().observeAll().first()

    suspend fun allTemplates(): List<Template> = database.templateDao().observeAll().first()

    /** Новую открытку добавляет, существующую обновляет. Возвращает id. */
    suspend fun save(): Long {
        val postcard = _draft.value
        if (postcard.id == 0L) {
            val newId = database.postcardDao().insert(postcard)
            _draft.update { it.copy(id = newId) }
        } else {
            database.postcardDao().update(postcard)
        }
        return _draft.value.id
    }

    companion object {
        private const val KEY_CAMERA_PHOTO = "camera_photo"
        private const val KEY_PICKING_BACKGROUND = "picking_background"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as OtkrytochkaApp
                EditorViewModel(createSavedStateHandle(), app.database, app.photoStorage)
            }
        }
    }
}
