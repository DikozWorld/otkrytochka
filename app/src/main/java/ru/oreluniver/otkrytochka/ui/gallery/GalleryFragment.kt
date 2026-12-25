package ru.oreluniver.otkrytochka.ui.gallery

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.databinding.FragmentGalleryBinding
import ru.oreluniver.otkrytochka.ui.common.CrudViewModel
import ru.oreluniver.otkrytochka.ui.common.collectWhenStarted
import ru.oreluniver.otkrytochka.ui.common.idArgument
import ru.oreluniver.otkrytochka.ui.common.showDeleted

/** Галерея созданных открыток. */
class GalleryFragment : Fragment(R.layout.fragment_gallery) {

    private val viewModel: CrudViewModel<Postcard> by viewModels {
        CrudViewModel.factory { it.postcardDao() }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentGalleryBinding.bind(view)
        val adapter = PostcardAdapter(
            onClick = { postcard ->
                findNavController().navigate(R.id.postcardEditFragment, idArgument(postcard.id))
            },
            onSend = { postcard ->
                findNavController().navigate(R.id.sendFragment, idArgument(postcard.id))
            },
            onDelete = { postcard ->
                viewModel.delete(postcard)
                view.showDeleted(onUndo = { viewModel.restore(postcard) })
            }
        )
        binding.list.adapter = adapter
        binding.createButton.setOnClickListener { openEditorTab() }

        collectWhenStarted(viewModel.items) { postcards ->
            adapter.submitList(postcards)
            binding.emptyState.isVisible = postcards?.isEmpty() == true
        }
    }

    private fun openEditorTab() {
        val navController = findNavController()
        // Те же параметры, что у нижнего меню: переключаем вкладку, а не кладём экран поверх
        navController.navigate(R.id.editorFragment, null, navOptions {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        })
    }
}
