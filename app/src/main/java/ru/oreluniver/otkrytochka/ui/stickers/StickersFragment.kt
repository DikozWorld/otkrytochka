package ru.oreluniver.otkrytochka.ui.stickers

import androidx.fragment.app.viewModels
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.data.model.StickerImage
import ru.oreluniver.otkrytochka.ui.common.CrudListFragment
import ru.oreluniver.otkrytochka.ui.common.CrudViewModel
import ru.oreluniver.otkrytochka.ui.common.Row

/** Список наклеек. */
class StickersFragment : CrudListFragment<Sticker>(
    intro = R.string.stickers_intro,
    addLabel = R.string.stickers_add,
    editScreen = R.id.stickerEditFragment
) {

    override val viewModel: CrudViewModel<Sticker> by viewModels {
        CrudViewModel.factory { it.stickerDao() }
    }

    override fun toRow(item: Sticker) = Row(
        id = item.id,
        title = item.name,
        subtitle = item.category,
        image = StickerImage.byUrl(item.imageUrl).drawable
    )
}
