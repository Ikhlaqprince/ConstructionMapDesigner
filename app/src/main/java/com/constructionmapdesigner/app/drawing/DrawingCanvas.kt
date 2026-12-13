package com.constructionmapdesigner.app.drawing

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.abs

class DrawingCanvas(context: Context) : View(context) {
    val engine = DrawingEngine()
    val gridRenderer = GridRenderer()
    val snapEngine = SnapEngine()
    private val touch = TouchController()

    var activeTool = DrawingTool.PEN
        set(value) { field = value; invalidate() }

    private var zoom = 1f
    private var offsetX = 0f
    private var offsetY = 0f
    private var lastX = 0f
    private var lastY = 0f
    private var drawing = false
    private var points = mutableListOf<PointF>()
    private var previewEnd: PointF? = null

    private val bg = Paint().apply { color = Color.rgb(250, 252, 255) }
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(25, 65, 105); style = Paint.Style.STROKE
        strokeWidth = 3.5f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val preview = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(35, 125, 190); style = Paint.Style.STROKE
        strokeWidth = 3.5f
        pathEffect = android.graphics.DashPathEffect(floatArrayOf(9f, 7f), 0f)
    }

    private val scaleDetector = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(d: ScaleGestureDetector): Boolean {
                val old = zoom
                zoom = (zoom * d.scaleFactor).coerceIn(0.25f, 4f)
                val factor = zoom / old
                offsetX = d.focusX - (d.focusX - offsetX) * factor
                offsetY = d.focusY - (d.focusY - offsetY) * factor
                invalidate()
                return true
            }
        })

    init {
        contentDescription = "2D drawing workspace"
        isFocusable = true
    }

    fun undo() = engine.undo().also { invalidate() }
    fun redo() = engine.redo().also { invalidate() }
    fun zoomIn() = setZoom(zoom * 1.2f)
    fun zoomOut() = setZoom(zoom / 1.2f)
    fun zoomPercent() = (zoom * 100f).toInt()
    fun resetView() { zoom = 1f; offsetX = 0f; offsetY = 0f; invalidate() }
    fun toggleGrid(): Boolean {
        gridRenderer.enabled = !gridRenderer.enabled
        invalidate()
        return gridRenderer.enabled
    }
    private fun setZoom(value: Float) {
        val next = value.coerceIn(0.25f, 4f)
        val factor = next / zoom
        offsetX = width / 2f - (width / 2f - offsetX) * factor
        offsetY = height / 2f - (height / 2f - offsetY) * factor
        zoom = next
        invalidate()
    }
    private fun world(x: Float, y: Float) =
        touch.toWorld(x, y, zoom, offsetX, offsetY)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)
        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(zoom, zoom)
        gridRenderer.draw(canvas, width.toFloat(), height.toFloat())
        engine.getElements().forEach { drawElement(canvas, it, ink) }
        if (drawing && points.isNotEmpty()) {
            drawElement(canvas, DrawingElement(activeTool, points + listOfNotNull(previewEnd)), preview)
        }
        canvas.restore()
    }

    private fun drawElement(canvas: Canvas, e: DrawingElement, paint: Paint) {
        if (e.points.isEmpty()) return
        paint.color = if (paint === preview) Color.rgb(35, 125, 190) else e.color
        paint.strokeWidth = e.strokeWidth
        val first = e.points.first()
        val last = e.points.last()
        when (e.type) {
            DrawingTool.PEN -> {
                if (e.points.size == 1) canvas.drawCircle(first.x, first.y, paint.strokeWidth / 2f, paint)
                else {
                    val path = Path().apply {
                        moveTo(first.x, first.y)
                        for (i in 1 until e.points.size) lineTo(e.points[i].x, e.points[i].y)
                    }
                    canvas.drawPath(path, paint)
                }
            }
            DrawingTool.LINE -> canvas.drawLine(first.x, first.y, last.x, last.y, paint)
            DrawingTool.RECTANGLE -> canvas.drawRect(
                minOf(first.x, last.x), minOf(first.y, last.y),
                maxOf(first.x, last.x), maxOf(first.y, last.y), paint
            )
            else -> Unit
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        if (event.pointerCount > 1 || scaleDetector.isInProgress) {
            drawing = false
            points.clear()
            return true
        }
        val x = event.x
        val y = event.y
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = x; lastY = y
                if (activeTool == DrawingTool.PAN) return true
                val rawPoint = world(x, y)
                val p = if (activeTool == DrawingTool.PEN || activeTool == DrawingTool.ERASER) {
                    rawPoint
                } else {
                    snapEngine.snap(rawPoint)
                }
                if (activeTool == DrawingTool.ERASER) {
                    engine.eraseAt(p, 24f / zoom)
                    invalidate()
                    return true
                }
                drawing = true
                points = mutableListOf(p)
                previewEnd = p
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (activeTool == DrawingTool.PAN) {
                    offsetX += x - lastX; offsetY += y - lastY
                    lastX = x; lastY = y
                    invalidate()
                    return true
                }
                if (drawing) {
                    val rawPoint = world(x, y)
                    val p = if (activeTool == DrawingTool.PEN) rawPoint else snapEngine.snap(rawPoint)
                    if (activeTool == DrawingTool.PEN) {
                        val old = points.lastOrNull()
                        if (old == null || abs(old.x - p.x) + abs(old.y - p.y) > 1f) points.add(p)
                    } else previewEnd = p
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (activeTool == DrawingTool.PAN) return true
                if (drawing && points.isNotEmpty()) {
                    val rawEnd = world(x, y)
                    val end = if (activeTool == DrawingTool.PEN) rawEnd else snapEngine.snap(rawEnd)
                    val finalPoints = when (activeTool) {
                        DrawingTool.PEN -> points.toList()
                        DrawingTool.LINE, DrawingTool.RECTANGLE -> listOf(points.first(), end)
                        else -> emptyList()
                    }
                    if (finalPoints.isNotEmpty()) engine.add(DrawingElement(activeTool, finalPoints))
                }
                drawing = false; points.clear(); previewEnd = null
                invalidate()
                return true
            }
        }
        return true
    }
}
