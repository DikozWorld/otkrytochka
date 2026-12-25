package ru.oreluniver.otkrytochka.ui.gallery

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.databinding.FragmentGalleryBinding

/** Галерея созданных открыток. Пока показывает только пустое состояние. */
class GalleryFragment : Fragment(R.layout.fragment_gallery) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentGalleryBinding.bind(view)

        binding.createButton.setOnClickListener {
            val navController = findNavController()
            // Те же параметры, что у нижнего меню: переключаем вкладку, а не кладём экран поверх
            navController.navigate(R.id.editorFragment, null, navOptions {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            })
        }
    }
}
