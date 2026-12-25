package ru.oreluniver.otkrytochka.ui.greeting

import android.os.Bundle
import android.view.View
import androidx.core.view.children
import androidx.core.view.isEmpty
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.network.LoadState
import ru.oreluniver.otkrytochka.databinding.FragmentGreetingBinding
import ru.oreluniver.otkrytochka.ui.common.collectWhenStarted
import ru.oreluniver.otkrytochka.ui.common.show

/** Случайное поздравление из интернета. Выбранный текст возвращается в редактор. */
class GreetingFragment : Fragment(R.layout.fragment_greeting) {

    private val viewModel: GreetingViewModel by viewModels { GreetingViewModel.Factory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentGreetingBinding.bind(view)
        binding.loadState.retryButton.setOnClickListener { viewModel.reload() }
        binding.nextButton.setOnClickListener { viewModel.next() }
        binding.insertButton.setOnClickListener {
            val result = Bundle().apply { putString(KEY_TEXT, binding.greetingText.text.toString()) }
            setFragmentResult(REQUEST_GREETING, result)
            findNavController().popBackStack()
        }

        collectWhenStarted(viewModel.state) { state ->
            val content = (state as? LoadState.Content)?.data
            binding.loadState.show(state)
            binding.greetingScroll.isVisible = content != null
            binding.nextButton.isEnabled = content != null
            binding.insertButton.isEnabled = content != null
            if (content != null) {
                binding.greetingText.text = content.current.text
                showCategories(binding.categoryGroup, content)
            }
        }
    }

    /** Темы приходят с сервера, поэтому кнопки для них создаются в коде. */
    private fun showCategories(group: ChipGroup, state: GreetingUiState) {
        if (group.isEmpty()) {
            for (category in state.categories) {
                val chip = layoutInflater.inflate(R.layout.item_category_chip, group, false) as Chip
                chip.id = View.generateViewId()
                chip.text = category
                chip.setOnClickListener { viewModel.selectCategory(category) }
                group.addView(chip)
            }
        }
        group.children.filterIsInstance<Chip>()
            .find { it.text == state.current.category }
            ?.let { group.check(it.id) }
    }

    companion object {
        const val REQUEST_GREETING = "greeting"
        const val KEY_TEXT = "text"
    }
}
