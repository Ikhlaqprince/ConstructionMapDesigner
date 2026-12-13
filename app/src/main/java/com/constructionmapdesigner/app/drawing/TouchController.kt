package com.constructionmapdesigner.app.drawing

import android.graphics.PointF

class TouchController {
    fun toWorld(x: Float, y: Float, scale: Float, offsetX: Float, offsetY: Float): PointF {
        val s = scale.coerceAtLeast(0.01f)
        return PointF((x - offsetX) / s, (y - offsetY) / s)
    }
}
