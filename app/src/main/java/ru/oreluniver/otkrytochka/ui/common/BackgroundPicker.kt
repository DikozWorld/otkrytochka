package ru.oreluniver.otkrytochka.ui.common

import com.google.android.material.chip.ChipGroup
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.PostcardBackground

private val backgroundByChip = mapOf(
    R.id.chip_pink to PostcardBackground.PINK,
    R.id.chip_blue to PostcardBackground.BLUE,
    R.id.chip_yellow to PostcardBackground.YELLOW,
    R.id.chip_green to PostcardBackground.GREEN
)

/** Выбранный цвет в группе из view_background_picker.xml. */
var ChipGroup.selectedBackground: PostcardBackground
    get() = backgroundByChip[checkedChipId] ?: PostcardBackground.PINK
    set(value) = check(backgroundByChip.entries.first { it.value == value }.key)
