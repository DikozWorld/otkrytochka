package ru.oreluniver.otkrytochka.ui.templates

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Template
import ru.oreluniver.otkrytochka.databinding.FragmentTemplateEditBinding
import ru.oreluniver.otkrytochka.ui.common.ARG_ID
import ru.oreluniver.otkrytochka.ui.common.CrudViewModel
import ru.oreluniver.otkrytochka.ui.common.preferRussianKeyboard
import ru.oreluniver.otkrytochka.ui.common.selectedBackground

/** Добавление и изменение шаблона. */
class TemplateEditFragment : Fragment(R.layout.fragment_template_edit) {

    private val viewModel: CrudViewModel<Template> by viewModels {
        CrudViewModel.factory { it.templateDao() }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentTemplateEditBinding.bind(view)
        val id = requireArguments().getLong(ARG_ID)
        preferRussianKeyboard(binding.nameInput, binding.textInput)

        // После поворота поля восстановит сама система, второй раз заполнять их нельзя
        if (id != 0L && savedInstanceState == null) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.getById(id)?.let { fill(binding, it) }
            }
        }
        binding.saveButton.setOnClickListener { save(binding, id) }
    }

    private fun fill(binding: FragmentTemplateEditBinding, item: Template) {
        binding.nameInput.setText(item.name)
        binding.textInput.setText(item.defaultText)
        binding.backgroundPicker.root.selectedBackground = item.background
    }

    private fun save(binding: FragmentTemplateEditBinding, id: Long) {
        val name = binding.nameInput.text.toString().trim()
        if (name.isEmpty()) {
            binding.nameLayout.error = getString(R.string.error_name)
            return
        }
        val item = Template(
            id = id,
            name = name,
            defaultText = binding.textInput.text.toString().trim(),
            background = binding.backgroundPicker.root.selectedBackground
        )
        binding.saveButton.isEnabled = false // защита от двойного нажатия
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.save(item)
            findNavController().popBackStack()
        }
    }
}
