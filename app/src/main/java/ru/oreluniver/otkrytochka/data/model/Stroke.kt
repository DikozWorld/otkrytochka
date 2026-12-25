package ru.oreluniver.otkrytochka.data.model

import kotlinx.serialization.Serializable

/**
 * Одна линия, нарисованная пальцем. [points] — это x1, y1, x2, y2 и так далее.
 * Координаты и толщина записаны в долях ширины открытки, поэтому рисунок не съезжает
 * на экранах другого размера и на готовой картинке.
 */
@Serializable
data class Stroke(
    val color: Int,
    val width: Float,
    val points: List<Float>
)
