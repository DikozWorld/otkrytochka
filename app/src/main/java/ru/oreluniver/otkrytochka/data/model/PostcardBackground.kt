package ru.oreluniver.otkrytochka.data.model

import androidx.annotation.ColorRes
import ru.oreluniver.otkrytochka.R

/** Цвета фона открытки. Room сохраняет enum в базу по имени. */
enum class PostcardBackground(@param:ColorRes val color: Int) {
    PINK(R.color.postcard_pink),
    BLUE(R.color.postcard_blue),
    YELLOW(R.color.postcard_yellow),
    GREEN(R.color.postcard_green)
}
