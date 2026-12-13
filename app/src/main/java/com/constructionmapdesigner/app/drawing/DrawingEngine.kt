package com.constructionmapdesigner.app.drawing

import android.graphics.Color
import android.graphics.PointF
import kotlin.math.hypot

enum class DrawingTool {
    PEN, LINE, RECTANGLE, ERASER, PAN, WALL, ROOM
}

data class DrawingElement(
    val type: DrawingTool,
    val points: List<PointF>,
    val color: Int = Color.rgb(25, 65, 105),
    val strokeWidth: Float = 3.5f,
    val wallThicknessMm: Double = 0.0
) {
    fun copyDeep() = copy(points = points.map { PointF(it.x, it.y) })
}

class DrawingEngine(private val historyLimit: Int = 100) {
    private val elements = mutableListOf<DrawingElement>()
    private val undoStack = ArrayDeque<List<DrawingElement>>()
    private val redoStack = ArrayDeque<List<DrawingElement>>()

    val canUndo get() = undoStack.isNotEmpty()
    val canRedo get() = redoStack.isNotEmpty()
    fun getElements() = elements.map { it.copyDeep() }

    fun add(element: DrawingElement) {
        if (element.points.isEmpty()) return
        saveState()
        elements.add(element.copyDeep())
        redoStack.clear()
    }

    fun eraseAt(point: PointF, radius: Float): Boolean {
        val index = elements.indexOfLast { e -> isHit(e, point, radius) }
        if (index < 0) return false
        saveState()
        elements.removeAt(index)
        redoStack.clear()
        return true
    }

    private fun isHit(element: DrawingElement, point: PointF, radius: Float): Boolean {
        val pts = element.points
        if (pts.isEmpty()) return false
        if (pts.size == 1) return distance(pts[0], point) <= radius

        if ((element.type == DrawingTool.RECTANGLE || element.type == DrawingTool.ROOM) && pts.size >= 2) {
            val a = pts.first()
            val b = pts.last()
            val left = minOf(a.x, b.x)
            val right = maxOf(a.x, b.x)
            val top = minOf(a.y, b.y)
            val bottom = maxOf(a.y, b.y)
            val corners = listOf(
                PointF(left, top), PointF(right, top),
                PointF(right, bottom), PointF(left, bottom),
                PointF(left, top)
            )
            return corners.zipWithNext().any { (p1, p2) ->
                distanceToSegment(point, p1, p2) <= radius
            }
        }
        return pts.zipWithNext().any { (p1, p2) ->
            distanceToSegment(point, p1, p2) <= radius
        }
    }

    private fun distance(a: PointF, b: PointF): Float =
        hypot(a.x - b.x, a.y - b.y)

    private fun distanceToSegment(p: PointF, a: PointF, b: PointF): Float {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val lengthSquared = dx * dx + dy * dy
        if (lengthSquared == 0f) return distance(p, a)
        val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / lengthSquared)
            .coerceIn(0f, 1f)
        val projection = PointF(a.x + t * dx, a.y + t * dy)
        return distance(p, projection)
    }

    fun undo(): Boolean {
        if (undoStack.isEmpty()) return false
        redoStack.addLast(snapshot())
        restore(undoStack.removeLast())
        return true
    }

    fun redo(): Boolean {
        if (redoStack.isEmpty()) return false
        undoStack.addLast(snapshot())
        restore(redoStack.removeLast())
        return true
    }

    private fun saveState() {
        undoStack.addLast(snapshot())
        while (undoStack.size > historyLimit) undoStack.removeFirst()
    }
    private fun snapshot() = elements.map { it.copyDeep() }
    private fun restore(state: List<DrawingElement>) {
        elements.clear()
        elements.addAll(state.map { it.copyDeep() })
    }
}
