package ru.oreluniver.otkrytochka.ui.common

import android.os.Bundle
import android.view.View
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Identifiable
import ru.oreluniver.otkrytochka.databinding.FragmentListBinding

/**
 * Экран со списком записей и кнопкой «Добавить».
 * Наследники говорят только, откуда брать данные и как показать одну запись.
 */
abstract class CrudListFragment<T : Identifiable>(
    @param:StringRes private val intro: Int,
    @param:StringRes private val addLabel: Int,
    @param:IdRes private val editScreen: Int
) : Fragment(R.layout.fragment_list) {

    protected abstract val viewModel: CrudViewModel<T>

    protected abstract fun toRow(item: T): Row

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentListBinding.bind(view)
        val adapter = RowAdapter(onClick = ::openEditor, onDelete = { id -> delete(view, id) })

        binding.intro.setText(intro)
        binding.addButton.setText(addLabel)
        binding.addButton.setOnClickListener { openEditor(id = 0) }
        binding.list.adapter = adapter

        collectWhenStarted(viewModel.items) { items ->
            adapter.submitList(items?.map(::toRow))
            binding.emptyText.isVisible = items?.isEmpty() == true
        }
    }

    private fun openEditor(id: Long) {
        findNavController().navigate(editScreen, idArgument(id))
    }

    private fun delete(view: View, id: Long) {
        val item = viewModel.items.value?.find { it.id == id } ?: return
        viewModel.delete(item)
        view.showDeleted(onUndo = { viewModel.restore(item) })
    }
}
