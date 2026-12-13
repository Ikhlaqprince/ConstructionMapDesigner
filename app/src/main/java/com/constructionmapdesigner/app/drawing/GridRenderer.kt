package com.constructionmapdesigner.app.drawing

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import kotlin.math.floor
import kotlin.math.roundToInt

class GridRenderer(var spacingPx: Float = 40f, var enabled: Boolean = true) {
    private val minor = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(229, 235, 242); strokeWidth = 1f
    }
    private val major = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(207, 218, 230); strokeWidth = 1.4f
    }

    fun draw(canvas: Canvas, width: Float, height: Float) {
        if (!enabled || spacingPx <= 0f) return
        val v = FloatArray(9)
        canvas.matrix.getValues(v)
        val scale = v[Matrix.MSCALE_X].coerceAtLeast(0.01f)
        val left = -v[Matrix.MTRANS_X] / scale
        val top = -v[Matrix.MTRANS_Y] / scale
        val right = (width - v[Matrix.MTRANS_X]) / scale
        val bottom = (height - v[Matrix.MTRANS_Y]) / scale
        var x = floor(left / spacingPx) * spacingPx
        while (x <= right) {
            val p = if ((x / spacingPx).roundToInt() % 5 == 0) major else minor
            canvas.drawLine(x, top, x, bottom, p)
            x += spacingPx
        }
        var y = floor(top / spacingPx) * spacingPx
        while (y <= bottom) {
            val p = if ((y / spacingPx).roundToInt() % 5 == 0) major else minor
            canvas.drawLine(left, y, right, y, p)
            y += spacingPx
        }
    }
}
