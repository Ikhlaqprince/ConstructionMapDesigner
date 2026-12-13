package com.constructionmapdesigner.app.drawing

import android.graphics.PointF
import kotlin.math.round

class SnapEngine(var gridSize: Float = 40f, var enabled: Boolean = true) {
    fun snap(p: PointF): PointF {
        if (!enabled || gridSize <= 0f) return PointF(p.x, p.y)
        return PointF(round(p.x / gridSize) * gridSize, round(p.y / gridSize) * gridSize)
    }
}
