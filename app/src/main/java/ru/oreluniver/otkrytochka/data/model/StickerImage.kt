package ru.oreluniver.otkrytochka.data.model

import androidx.annotation.DrawableRes
import ru.oreluniver.otkrytochka.R

/** Встроенные картинки наклеек. В базе хранится только адрес [url]. */
enum class StickerImage(val url: String, @param:DrawableRes val drawable: Int) {
    HEART("sticker://heart", R.drawable.sticker_heart),
    STAR("sticker://star", R.drawable.sticker_star),
    FLOWER("sticker://flower", R.drawable.sticker_flower),
    BALLOON("sticker://balloon", R.drawable.sticker_balloon),
    SUN("sticker://sun", R.drawable.sticker_sun),
    GIFT("sticker://gift", R.drawable.sticker_gift);

    companion object {
        fun byUrl(url: String): StickerImage = entries.find { it.url == url } ?: HEART
    }
}
