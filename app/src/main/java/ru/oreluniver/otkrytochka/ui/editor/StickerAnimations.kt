package ru.oreluniver.otkrytochka.ui.editor

import android.animation.AnimatorSet
import android.animation.Keyframe
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.util.Property
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import ru.oreluniver.otkrytochka.R
import ru.oreluniver.otkrytochka.data.model.StickerImage

/** У каждой наклейки своё движение: сердце бьётся, шарик взлетает, подарок трясётся. */
fun View.playStickerAnimation(image: StickerImage) {
    // Повторное нажатие начинает анимацию заново, а не накладывает вторую поверх первой
    (getTag(R.id.sticker_animator) as? AnimatorSet)?.cancel()
    resetTransform()

    val height = height.toFloat()
    val animator = AnimatorSet()
    when (image) {
        StickerImage.HEART -> animator.playTogether(
            animate(View.SCALE_X, 900, 1f, 1.35f, 1f, 1.35f, 1f),
            animate(View.SCALE_Y, 900, 1f, 1.35f, 1f, 1.35f, 1f)
        )
        StickerImage.STAR -> animator.playTogether(
            animate(View.ROTATION, 900, 0f, 360f),
            animate(View.SCALE_X, 900, 1f, 1.4f, 1f),
            animate(View.SCALE_Y, 900, 1f, 1.4f, 1f)
        )
        StickerImage.FLOWER -> {
            // Цветок качается вокруг нижнего края, как на стебле
            pivotY = height
            animator.play(animate(View.ROTATION, 1200, 0f, 25f, -25f, 15f, -15f, 0f))
        }
        StickerImage.BALLOON -> animator.playTogether(
            animate(View.TRANSLATION_Y, 1500, 0f, -height * 0.7f, -height * 0.6f, 0f),
            animate(View.ROTATION, 1500, 0f, 10f, -10f, 0f)
        )
        StickerImage.SUN -> animator.playTogether(
            animate(View.ROTATION, 1500, 0f, 180f),
            animate(View.SCALE_X, 1500, 1f, 1.25f, 1f),
            animate(View.SCALE_Y, 1500, 1f, 1.25f, 1f)
        )
        StickerImage.GIFT -> animator.playTogether(
            animate(View.ROTATION, 800, 0f, -14f, 14f, -14f, 14f, 0f),
            animate(View.TRANSLATION_Y, 800, 0f, -height * 0.25f, 0f)
        )
    }
    setTag(R.id.sticker_animator, animator)
    animator.start()
}

/** Новая наклейка «выпрыгивает» на открытку. */
fun View.playStickerAppearance() {
    scaleX = 0f
    scaleY = 0f
    animate()
        .scaleX(1f)
        .scaleY(1f)
        .setDuration(350)
        .setInterpolator(OvershootInterpolator(2.5f))
        .start()
}

/** Плавно проводит свойство через все [values], деля время между ними поровну. */
private fun View.animate(
    property: Property<View, Float>,
    durationMs: Long,
    vararg values: Float
): ObjectAnimator {
    val frames = values.mapIndexed { index, value ->
        Keyframe.ofFloat(index.toFloat() / (values.size - 1), value).apply {
            interpolator = AccelerateDecelerateInterpolator()
        }
    }
    val holder = PropertyValuesHolder.ofKeyframe(property, *frames.toTypedArray())
    return ObjectAnimator.ofPropertyValuesHolder(this, holder).setDuration(durationMs)
}

private fun View.resetTransform() {
    animate().cancel()
    rotation = 0f
    translationY = 0f
    scaleX = 1f
    scaleY = 1f
    pivotX = width / 2f
    pivotY = height / 2f
}
