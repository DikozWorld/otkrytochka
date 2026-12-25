package ru.oreluniver.otkrytochka.ui.editor

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.data.model.StickerImage
import ru.oreluniver.otkrytochka.databinding.FragmentEditorBinding
import ru.oreluniver.otkrytochka.ui.common.collectWhenStarted
import ru.oreluniver.otkrytochka.ui.common.idArgument
import ru.oreluniver.otkrytochka.ui.common.preferRussianKeyboard
import ru.oreluniver.otkrytochka.ui.common.selectedBackground
import ru.oreluniver.otkrytochka.ui.common.show
import ru.oreluniver.otkrytochka.ui.common.showStickers
import ru.oreluniver.otkrytochka.ui.greeting.GreetingFragment

/** Редактор: создаёт новую открытку или меняет сохранённую. */
class EditorFragment : Fragment(R.layout.fragment_editor) {

    private val viewModel: EditorViewModel by viewModels { EditorViewModel.Factory }

    private val photoPicker = PhotoPicker(
        fragment = this,
        onPicked = ::addImage,
        onTaken = { viewModel.onCameraPhotoTaken() }
    )

    /** Наклейки, которые уже видны: анимация появления нужна только новым. */
    private var shownStickerIds: Set<Long>? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentEditorBinding.bind(view)
        shownStickerIds = null

        setupFields(binding)
        setupDrawing(binding)
        setupButtons(binding)
        setFragmentResultListener(GreetingFragment.REQUEST_GREETING) { _, result ->
            viewModel.onGreetingSelected(result.getString(GreetingFragment.KEY_TEXT).orEmpty())
        }

        collectWhenStarted(viewModel.draft) { postcard -> render(binding, postcard) }
        collectWhenStarted(viewModel.selectedStickers) { stickers -> renderStickers(binding, stickers) }
        collectWhenStarted(viewModel.isDrawing) { isDrawing ->
            binding.postcard.drawing.isDrawingEnabled = isDrawing
            binding.drawingTools.isVisible = isDrawing
            binding.drawButton.setText(if (isDrawing) R.string.draw_finish else R.string.draw_start)
        }
    }

    private fun setupFields(binding: FragmentEditorBinding) {
        preferRussianKeyboard(binding.titleInput, binding.textInput)
        binding.titleInput.doAfterTextChanged { viewModel.onTitleChanged(it.toString()) }
        binding.textInput.doAfterTextChanged {
            binding.textLayout.error = null
            viewModel.onTextChanged(it.toString())
        }
        binding.backgroundPicker.root.setOnCheckedStateChangeListener { group, _ ->
            viewModel.onBackgroundSelected(group.selectedBackground)
        }
    }

    private fun setupDrawing(binding: FragmentEditorBinding) {
        val canvas = binding.postcard.drawing
        canvas.onStrokeDrawn = viewModel::onStrokeDrawn
        fun updateBrush() {
            val color = when (binding.brushGroup.checkedChipId) {
                R.id.chip_brush_blue -> R.color.brush_blue
                R.id.chip_brush_green -> R.color.brush_green
                R.id.chip_brush_gold -> R.color.brush_gold
                R.id.chip_brush_white -> R.color.white
                else -> R.color.brush_red
            }
            canvas.brushColor = ContextCompat.getColor(requireContext(), color)
        }
        updateBrush()
        binding.brushGroup.setOnCheckedStateChangeListener { _, _ -> updateBrush() }
        binding.drawButton.setOnClickListener { viewModel.toggleDrawing() }
        binding.undoButton.setOnClickListener { viewModel.undoStroke() }
        binding.clearButton.setOnClickListener { viewModel.clearDrawing() }
    }

    private fun setupButtons(binding: FragmentEditorBinding) {
        binding.templateButton.setOnClickListener { chooseTemplate() }
        binding.greetingButton.setOnClickListener {
            findNavController().navigate(R.id.greetingFragment)
        }
        binding.backgroundImageButton.setOnClickListener {
            if (viewModel.draft.value.backgroundImageUri == null) {
                pickImage(forBackground = true)
            } else {
                viewModel.onBackgroundImageRemoved()
            }
        }
        binding.stickersButton.setOnClickListener { chooseStickers() }
        binding.photoButton.setOnClickListener { choosePhoto() }
        binding.saveButton.setOnClickListener {
            saveAnd(binding) { findNavController().popBackStack(R.id.galleryFragment, false) }
        }
        binding.toSendButton.setOnClickListener {
            saveAnd(binding) { id ->
                // Редактор убираем из истории: в нём должна начаться новая открытка
                findNavController().navigate(R.id.sendFragment, idArgument(id), navOptions {
                    popUpTo(R.id.galleryFragment)
                })
            }
        }
    }

    private fun render(binding: FragmentEditorBinding, postcard: Postcard) {
        binding.titleInput.setTextIfChanged(postcard.title)
        binding.textInput.setTextIfChanged(postcard.text)
        binding.backgroundPicker.root.selectedBackground = postcard.background
        binding.postcard.show(postcard, getString(R.string.editor_preview_placeholder))
        binding.photoButton.setText(
            if (postcard.photoUri == null) R.string.editor_photo else R.string.editor_photo_change
        )
        binding.backgroundImageButton.setText(
            if (postcard.backgroundImageUri == null) {
                R.string.background_image_add
            } else {
                R.string.background_image_remove
            }
        )
        binding.undoButton.isEnabled = postcard.drawing.isNotEmpty()
        binding.clearButton.isEnabled = postcard.drawing.isNotEmpty()
    }

    private fun renderStickers(binding: FragmentEditorBinding, stickers: List<Sticker>) {
        binding.postcard.showStickers(stickers) { image, sticker ->
            image.setOnClickListener {
                it.playStickerAnimation(StickerImage.byUrl(sticker.imageUrl))
            }
            if (shownStickerIds?.contains(sticker.id) == false) image.playStickerAppearance()
        }
        shownStickerIds = stickers.map { it.id }.toSet()
    }

    private fun chooseTemplate() {
        viewLifecycleOwner.lifecycleScope.launch {
            val templates = viewModel.allTemplates()
            val names = templates.map { it.name }.toTypedArray()
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.editor_template)
                .setItems(names) { _, index -> viewModel.onTemplateSelected(templates[index]) }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun chooseStickers() {
        viewLifecycleOwner.lifecycleScope.launch {
            val stickers = viewModel.allStickers()
            val selectedIds = viewModel.draft.value.stickerIds
            val names = stickers.map { it.name }.toTypedArray()
            val checked = stickers.map { it.id in selectedIds }.toBooleanArray()
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.editor_stickers)
                .setMultiChoiceItems(names, checked) { _, index, isChecked -> checked[index] = isChecked }
                .setPositiveButton(R.string.done) { _, _ ->
                    viewModel.onStickersSelected(
                        stickers.filterIndexed { index, _ -> checked[index] }.map { it.id }
                    )
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun choosePhoto() {
        val actions = mutableListOf<Pair<Int, () -> Unit>>(
            R.string.photo_from_gallery to { pickImage(forBackground = false) },
            R.string.photo_from_camera to { takePhoto() }
        )
        if (viewModel.draft.value.photoUri != null) {
            actions += R.string.photo_remove to { viewModel.onPhotoRemoved() }
        }
        val names = actions.map { (name, _) -> getString(name) }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.photo_title)
            .setItems(names) { _, index -> actions[index].second() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun pickImage(forBackground: Boolean) {
        viewModel.isPickingBackground = forBackground
        photoPicker.pickFromGallery()
    }

    private fun takePhoto() {
        val started = photoPicker.takePhoto(viewModel.prepareCameraPhoto())
        if (!started) showMessage(R.string.error_no_camera)
    }

    private fun addImage(uri: Uri) {
        lifecycleScope.launch {
            if (!viewModel.addImage(uri)) showMessage(R.string.error_photo)
        }
    }

    private fun showMessage(@StringRes message: Int) {
        view?.let { Snackbar.make(it, message, Snackbar.LENGTH_LONG).show() }
    }

    /** Сохраняет открытку, а потом выполняет [action]. Пустую открытку сохранять не даёт. */
    private fun saveAnd(binding: FragmentEditorBinding, action: (id: Long) -> Unit) {
        if (viewModel.draft.value.text.isBlank()) {
            binding.textLayout.error = getString(R.string.error_text)
            binding.textInput.requestFocus()
            return
        }
        binding.saveButton.isEnabled = false // защита от двойного нажатия
        binding.toSendButton.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            action(viewModel.save())
        }
    }

    /** Без проверки курсор прыгал бы в начало после каждой буквы. */
    private fun EditText.setTextIfChanged(value: String) {
        if (text.toString() != value) setText(value)
    }
}
