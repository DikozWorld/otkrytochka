package ru.oreluniver.otkrytochka.ui.common

import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import coil.load
import coil.request.Disposable
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.Postcard
import ru.oreluniver.otkrytochka.data.model.Sticker
import ru.oreluniver.otkrytochka.data.model.StickerImage
import ru.oreluniver.otkrytochka.databinding.ViewPostcardBinding

/**
 * Показывает открытку. Возвращает картинки, которые начали загружаться:
 * перед отправкой нужно их дождаться.
 */
fun ViewPostcardBinding.show(postcard: Postcard, placeholder: String = ""): List<Disposable> {
    root.setCardBackgroundColor(ContextCompat.getColor(root.context, postcard.background.color))
    text.text = postcard.text.ifBlank { placeholder }
    // На пёстрой картинке текст без подложки не прочитать
    text.setBackgroundResource(
        if (postcard.backgroundImageUri == null) 0 else R.drawable.bg_text_on_image
    )
    drawing.strokes = postcard.drawing
    return listOfNotNull(
        photo.showImage(postcard.photoUri),
        backgroundImage.showImage(postcard.backgroundImageUri)
    )
}

/** Загружает картинку, только если она изменилась: открытка перерисовывается на каждую букву. */
private fun ImageView.showImage(uri: String?): Disposable? {
    isVisible = uri != null
    if (tag == uri) return null
    tag = uri
    return load(uri) {
        // Обычная, а не «аппаратная» картинка: только её можно перерисовать в файл для отправки
        allowHardware(false)
    }
}

fun ViewPostcardBinding.showStickers(
    items: List<Sticker>,
    onAdded: (ImageView, Sticker) -> Unit = { _, _ -> }
) {
    val size = root.resources.getDimensionPixelSize(R.dimen.sticker_size)
    stickers.removeAllViews()
    stickers.isVisible = items.isNotEmpty()
    for (sticker in items) {
        val image = ImageView(root.context)
        image.setImageResource(StickerImage.byUrl(sticker.imageUrl).drawable)
        image.contentDescription = sticker.name
        stickers.addView(image, size, size)
        onAdded(image, sticker)
    }
}
