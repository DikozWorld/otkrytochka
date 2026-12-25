package ru.oreluniver.otkrytochka.ui.stickers

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.data.model.StickerImage
import ru.oreluniver.otkrytochka.databinding.FragmentStickerEditBinding
import ru.oreluniver.otkrytochka.ui.common.ARG_ID
import ru.oreluniver.otkrytochka.ui.common.CrudViewModel
import ru.oreluniver.otkrytochka.ui.common.preferRussianKeyboard

/** Добавление и изменение наклейки. */
class StickerEditFragment : Fragment(R.layout.fragment_sticker_edit) {

    private val viewModel: CrudViewModel<Sticker> by viewModels {
        CrudViewModel.factory { it.stickerDao() }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentStickerEditBinding.bind(view)
        val id = requireArguments().getLong(ARG_ID)
        preferRussianKeyboard(binding.nameInput, binding.categoryInput)

        // После поворота поля восстановит сама система, второй раз заполнять их нельзя
        if (id != 0L && savedInstanceState == null) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.getById(id)?.let { fill(binding, it) }
            }
        }
        binding.saveButton.setOnClickListener { save(binding, id) }
    }

    private fun fill(binding: FragmentStickerEditBinding, item: Sticker) {
        binding.nameInput.setText(item.name)
        binding.categoryInput.setText(item.category)
        val image = StickerImage.byUrl(item.imageUrl)
        binding.imageGroup.check(imageByChip.entries.first { it.value == image }.key)
    }

    private fun save(binding: FragmentStickerEditBinding, id: Long) {
        val name = binding.nameInput.text.toString().trim()
        if (name.isEmpty()) {
            binding.nameLayout.error = getString(R.string.error_name)
            return
        }
        val image = imageByChip[binding.imageGroup.checkedChipId] ?: StickerImage.HEART
        val item = Sticker(
            id = id,
            name = name,
            imageUrl = image.url,
            category = binding.categoryInput.text.toString().trim()
        )
        binding.saveButton.isEnabled = false // защита от двойного нажатия
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.save(item)
            findNavController().popBackStack()
        }
    }

    private companion object {
        val imageByChip = mapOf(
            R.id.chip_heart to StickerImage.HEART,
            R.id.chip_star to StickerImage.STAR,
            R.id.chip_flower to StickerImage.FLOWER,
            R.id.chip_balloon to StickerImage.BALLOON,
            R.id.chip_sun to StickerImage.SUN,
            R.id.chip_gift to StickerImage.GIFT
        )
    }
}
