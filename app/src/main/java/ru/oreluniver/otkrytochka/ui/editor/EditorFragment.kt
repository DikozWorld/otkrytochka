package ru.oreluniver.otkrytochka.ui.editor

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.data.model.StickerImage
import ru.oreluniver.otkrytochka.databinding.FragmentEditorBinding
import ru.oreluniver.otkrytochka.ui.common.collectWhenStarted
import ru.oreluniver.otkrytochka.ui.common.preferRussianKeyboard
import ru.oreluniver.otkrytochka.ui.common.selectedBackground
import ru.oreluniver.otkrytochka.ui.common.showComingSoon
import ru.oreluniver.otkrytochka.ui.greeting.GreetingFragment

/** Редактор: создаёт новую открытку или меняет сохранённую. */
class EditorFragment : Fragment(R.layout.fragment_editor) {

    private val viewModel: EditorViewModel by viewModels { EditorViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentEditorBinding.bind(view)
        val backgroundGroup = binding.backgroundPicker.root
        preferRussianKeyboard(binding.titleInput, binding.textInput)

        binding.titleInput.doAfterTextChanged { viewModel.onTitleChanged(it.toString()) }
        binding.textInput.doAfterTextChanged {
            binding.textLayout.error = null
            viewModel.onTextChanged(it.toString())
        }
        backgroundGroup.setOnCheckedStateChangeListener { group, _ ->
            viewModel.onBackgroundSelected(group.selectedBackground)
        }
        binding.templateButton.setOnClickListener { chooseTemplate() }
        binding.greetingButton.setOnClickListener {
            findNavController().navigate(R.id.greetingFragment)
        }
        setFragmentResultListener(GreetingFragment.REQUEST_GREETING) { _, result ->
            viewModel.onGreetingSelected(result.getString(GreetingFragment.KEY_TEXT).orEmpty())
        }
        binding.stickersButton.setOnClickListener { chooseStickers() }
        binding.photoButton.setOnClickListener { it.showComingSoon() }
        binding.saveButton.setOnClickListener {
            saveAnd(binding) { findNavController().popBackStack(R.id.galleryFragment, false) }
        }
        binding.toSendButton.setOnClickListener {
            saveAnd(binding) {
                // Редактор убираем из истории: в нём должна начаться новая открытка
                findNavController().navigate(R.id.sendFragment, null, navOptions {
                    popUpTo(R.id.galleryFragment)
                })
            }
        }

        collectWhenStarted(viewModel.draft) { postcard -> render(binding, postcard) }
        collectWhenStarted(viewModel.selectedStickers) { stickers ->
            renderStickers(binding.previewStickers, stickers)
        }
    }

    private fun render(binding: FragmentEditorBinding, postcard: Postcard) {
        binding.titleInput.setTextIfChanged(postcard.title)
        binding.textInput.setTextIfChanged(postcard.text)
        binding.backgroundPicker.root.selectedBackground = postcard.background
        binding.previewText.text =
            postcard.text.ifBlank { getString(R.string.editor_preview_placeholder) }
        binding.postcardPreview.setCardBackgroundColor(
            ContextCompat.getColor(requireContext(), postcard.background.color)
        )
    }

    private fun renderStickers(container: LinearLayout, stickers: List<Sticker>) {
        val size = resources.getDimensionPixelSize(R.dimen.sticker_size)
        container.removeAllViews()
        for (sticker in stickers) {
            val image = ImageView(requireContext())
            image.setImageResource(StickerImage.byUrl(sticker.imageUrl).drawable)
            image.contentDescription = sticker.name
            container.addView(image, size, size)
        }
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

    /** Сохраняет открытку, а потом выполняет [action]. Пустую открытку сохранять не даёт. */
    private fun saveAnd(binding: FragmentEditorBinding, action: () -> Unit) {
        if (viewModel.draft.value.text.isBlank()) {
            binding.textLayout.error = getString(R.string.error_text)
            binding.textInput.requestFocus()
            return
        }
        binding.saveButton.isEnabled = false // защита от двойного нажатия
        binding.toSendButton.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.save()
            action()
        }
    }

    /** Без проверки курсор прыгал бы в начало после каждой буквы. */
    private fun EditText.setTextIfChanged(value: String) {
        if (text.toString() != value) setText(value)
    }
}
