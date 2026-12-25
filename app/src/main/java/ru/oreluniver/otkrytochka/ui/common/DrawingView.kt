package ru.oreluniver.otkrytochka.ui.common

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import ru.oreluniver.otkrytochka.data.model.Stroke

/** Прозрачный холст поверх открытки: показывает рисунок и, если разрешено, даёт рисовать пальцем. */
class DrawingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var strokes: List<Stroke> = emptyList()
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }

    /** Когда false, нажатия проходят сквозь холст к наклейкам. */
    var isDrawingEnabled = false
    var brushColor = Color.RED
    var onStrokeDrawn: (Stroke) -> Unit = {}

    private val currentPoints = mutableListOf<Float>()
    private val path = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (stroke in strokes) drawStroke(canvas, stroke.points, stroke.color, stroke.width)
        drawStroke(canvas, currentPoints, brushColor, BRUSH_WIDTH)
    }

    private fun drawStroke(canvas: Canvas, points: List<Float>, color: Int, brushWidth: Float) {
        if (points.size < 2) return
        val scale = width.toFloat()
        path.reset()
        path.moveTo(points[0] * scale, points[1] * scale)
        // Линия в ту же точку нужна, чтобы от короткого нажатия осталась точка
        path.lineTo(points[0] * scale, points[1] * scale)
        for (i in 2 until points.size - 1 step 2) {
            path.lineTo(points[i] * scale, points[i + 1] * scale)
        }
        paint.color = color
        paint.strokeWidth = brushWidth * scale
        canvas.drawPath(path, paint)
    }

    @SuppressLint("ClickableViewAccessibility") // рисование нельзя заменить обычным нажатием
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isDrawingEnabled || width == 0) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                // Иначе вместо рисования прокручивался бы экран
                parent.requestDisallowInterceptTouchEvent(true)
                currentPoints.clear()
                addPoint(event)
            }
            MotionEvent.ACTION_MOVE -> addPoint(event)
            MotionEvent.ACTION_UP -> {
                addPoint(event)
                val stroke = Stroke(brushColor, BRUSH_WIDTH, currentPoints.toList())
                currentPoints.clear()
                onStrokeDrawn(stroke)
            }
            MotionEvent.ACTION_CANCEL -> currentPoints.clear()
        }
        invalidate()
        return true
    }

    private fun addPoint(event: MotionEvent) {
        currentPoints += event.x / width
        currentPoints += event.y / width
    }

    private companion object {
        const val BRUSH_WIDTH = 0.02f
    }
}
