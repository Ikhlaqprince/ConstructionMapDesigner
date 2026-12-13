package com.constructionmapdesigner.app.activities

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.constructionmapdesigner.app.drawing.DrawingCanvas
import com.constructionmapdesigner.app.drawing.DrawingTool

class DrawingActivity : AppCompatActivity() {
    companion object { const val EXTRA_TYPE = "drawing_type" }
    private lateinit var canvasView: DrawingCanvas
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val type = intent.getStringExtra(EXTRA_TYPE) ?: "BUILDING"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(250, 252, 255))
        }
        val heading = TextView(this).apply {
            text = if (type == "SITE") "New Construction Site Layout" else "New Building Plan"
            textSize = 20f
            setTextColor(Color.rgb(25, 58, 91))
            setPadding(dp(16), dp(14), dp(16), dp(12))
        }
        root.addView(heading)
        status = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.rgb(90, 105, 122))
            setPadding(dp(16), dp(4), dp(16), dp(8))
        }
        root.addView(status)
        canvasView = DrawingCanvas(this)
        root.addView(makeToolbar())
        root.addView(canvasView, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        refreshStatus()
    }

    private fun makeToolbar(): View {
        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(Color.rgb(235, 241, 247))
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(5), dp(6), dp(5))
        }
        scroll.addView(row)
        button(row, "Pen") { canvasView.activeTool = DrawingTool.PEN }
        button(row, "Line") { canvasView.activeTool = DrawingTool.LINE }
        button(row, "Rect") { canvasView.activeTool = DrawingTool.RECTANGLE }
        button(row, "Erase") { canvasView.activeTool = DrawingTool.ERASER }
        button(row, "Pan") { canvasView.activeTool = DrawingTool.PAN }
        button(row, "Undo") { canvasView.undo() }
        button(row, "Redo") { canvasView.redo() }
        button(row, "Grid") {
            val on = canvasView.toggleGrid()
            Toast.makeText(this, if (on) "Grid on" else "Grid off", Toast.LENGTH_SHORT).show()
        }
        button(row, "−") { canvasView.zoomOut() }
        button(row, "+") { canvasView.zoomIn() }
        button(row, "Reset") { canvasView.resetView() }
        return scroll
    }

    private fun button(parent: LinearLayout, label: String, action: () -> Unit) {
        val view = TextView(this).apply {
            text = label; textSize = 13f
            setTextColor(Color.rgb(25, 65, 105))
            gravity = Gravity.CENTER
            setPadding(dp(13), dp(10), dp(13), dp(10))
            setBackgroundColor(Color.WHITE)
            isClickable = true; isFocusable = true
            setOnClickListener { action(); refreshStatus() }
        }
        val params = LinearLayout.LayoutParams(-2, dp(42))
        params.setMargins(dp(3), 0, dp(3), 0)
        parent.addView(view, params)
    }

    private fun refreshStatus() {
        val name = when (canvasView.activeTool) {
            DrawingTool.PEN -> "Pen"
            DrawingTool.LINE -> "Line"
            DrawingTool.RECTANGLE -> "Rectangle"
            DrawingTool.ERASER -> "Eraser"
            DrawingTool.PAN -> "Pan"
        }
        status.text = "Tool: $name  •  Zoom: ${canvasView.zoomPercent()}%"
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
