package ru.oreluniver.otkrytochka.ui.editor

import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.databinding.FragmentEditorBinding
import ru.oreluniver.otkrytochka.ui.showComingSoon

/** Редактор открытки. Пока умеет текст и цвет фона, холст и наклейки появятся позже. */
class EditorFragment : Fragment(R.layout.fragment_editor) {

    private val viewModel: EditorViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentEditorBinding.bind(view)

        binding.textInput.doAfterTextChanged { viewModel.onTextChanged(it.toString()) }
        binding.backgroundGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val color = when (checkedIds.firstOrNull()) {
                R.id.chip_blue -> R.color.postcard_blue
                R.id.chip_yellow -> R.color.postcard_yellow
                R.id.chip_green -> R.color.postcard_green
                else -> R.color.postcard_pink
            }
            viewModel.onBackgroundSelected(color)
        }
        binding.stickersButton.setOnClickListener { it.showComingSoon() }
        binding.photoButton.setOnClickListener { it.showComingSoon() }
        binding.toSendButton.setOnClickListener {
            findNavController().navigate(R.id.action_editor_to_send)
        }

        // Экран перерисовывается сам при каждом изменении состояния
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> render(binding, state) }
            }
        }
    }

    private fun render(binding: FragmentEditorBinding, state: EditorUiState) {
        binding.previewText.text =
            state.text.ifBlank { getString(R.string.editor_preview_placeholder) }
        binding.postcardPreview.setCardBackgroundColor(
            ContextCompat.getColor(requireContext(), state.background)
        )
    }
}
