package com.constructionmapdesigner.app.activities

import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.constructionmapdesigner.app.drawing.DrawingCanvas
import com.constructionmapdesigner.app.drawing.DrawingTool
import com.constructionmapdesigner.app.utils.ConstructionSettings
import com.constructionmapdesigner.app.utils.ConstructionSettingsStore
import com.constructionmapdesigner.app.utils.DimensionFormatter
import com.constructionmapdesigner.app.utils.LengthUnit

class DrawingActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TYPE = "drawing_type"
    }

    private lateinit var canvasView: DrawingCanvas
    private lateinit var status: TextView
    private lateinit var settings: ConstructionSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        settings = ConstructionSettingsStore.load(this)

        val type = intent.getStringExtra(EXTRA_TYPE) ?: "BUILDING"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(250, 252, 255))
        }

        val heading = TextView(this).apply {
            text = if (type == "SITE") {
                "New Construction Site Layout"
            } else {
                "New Building Plan"
            }
            textSize = 20f
            setTextColor(Color.rgb(25, 58, 91))
            setPadding(dp(16), dp(14), dp(16), dp(12))
        }

        root.addView(heading)

        status = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.rgb(70, 90, 110))
            setPadding(dp(16), dp(4), dp(16), dp(8))
        }

        root.addView(status)

        canvasView = DrawingCanvas(this).apply {
            displayUnit = settings.unit
            wallThicknessMm = settings.wallThicknessMm
        }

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
        button(row, "Wall") { canvasView.activeTool = DrawingTool.WALL }
        button(row, "Room") { canvasView.activeTool = DrawingTool.ROOM }
        button(row, "Rect") { canvasView.activeTool = DrawingTool.RECTANGLE }
        button(row, "Erase") { canvasView.activeTool = DrawingTool.ERASER }
        button(row, "Pan") { canvasView.activeTool = DrawingTool.PAN }
        button(row, "Undo") { canvasView.undo() }
        button(row, "Redo") { canvasView.redo() }

        button(row, "Grid") {
            val on = canvasView.toggleGrid()
            Toast.makeText(
                this,
                if (on) "Grid on" else "Grid off",
                Toast.LENGTH_SHORT
            ).show()
        }

        button(row, "−") { canvasView.zoomOut() }
        button(row, "+") { canvasView.zoomIn() }
        button(row, "Reset") { canvasView.resetView() }
        button(row, "Units") { showUnitDialog() }
        button(row, "Wall Size") { showWallThicknessDialog() }
        button(row, "Settings") { showConstructionSettings() }

        return scroll
    }

    private fun button(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val view = TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(Color.rgb(25, 65, 105))
            gravity = Gravity.CENTER
            setPadding(dp(13), dp(10), dp(13), dp(10))
            setBackgroundColor(Color.WHITE)
            isClickable = true
            isFocusable = true
            setOnClickListener {
                action()
                refreshStatus()
            }
        }

        val params = LinearLayout.LayoutParams(-2, dp(42))
        params.setMargins(dp(3), 0, dp(3), 0)
        parent.addView(view, params)
    }

    private fun showUnitDialog() {
        val units = LengthUnit.entries.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Select Measurement Unit")
            .setSingleChoiceItems(
                units.map { it.title }.toTypedArray(),
                units.indexOf(settings.unit)
            ) { dialog, which ->
                settings = settings.copy(unit = units[which])
                ConstructionSettingsStore.save(this, settings)
                canvasView.displayUnit = settings.unit
                dialog.dismiss()
                refreshStatus()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showWallThicknessDialog() {
        val options = arrayOf(
            "4 inches",
            "9 inches",
            "13 inches",
            "Custom thickness"
        )

        AlertDialog.Builder(this)
            .setTitle("Wall Thickness")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> setWallThickness(101.6)
                    1 -> setWallThickness(228.6)
                    2 -> setWallThickness(330.2)
                    3 -> showCustomWallThickness()
                }
            }
            .show()
    }

    private fun showCustomWallThickness() {
        val input = EditText(this).apply {
            hint = "Thickness in millimeters"
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(settings.wallThicknessMm.toString())
        }

        AlertDialog.Builder(this)
            .setTitle("Custom Wall Thickness")
            .setView(input)
            .setPositiveButton("Apply") { _, _ ->
                val value = input.text.toString().toDoubleOrNull()
                if (value == null || value < 25.4 || value > 2000.0) {
                    Toast.makeText(
                        this,
                        "Enter a value between 25.4 and 2000 mm",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    setWallThickness(value)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setWallThickness(mm: Double) {
        settings = settings.copy(wallThicknessMm = mm)
        ConstructionSettingsStore.save(this, settings)
        canvasView.wallThicknessMm = mm
        refreshStatus()
    }

    private fun showConstructionSettings() {
        val options = arrayOf(
            "Floor / Slab Height",
            "Ceiling Height",
            "Grid Spacing",
            "Show / Hide Dimensions"
        )

        AlertDialog.Builder(this)
            .setTitle("Construction Settings")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> editMeasurement(
                        "Floor / Slab Height",
                        settings.floorHeightMm
                    ) {
                        settings = settings.copy(floorHeightMm = it)
                        saveSettings()
                    }

                    1 -> editMeasurement(
                        "Ceiling Height",
                        settings.ceilingHeightMm
                    ) {
                        settings = settings.copy(ceilingHeightMm = it)
                        saveSettings()
                    }

                    2 -> editMeasurement(
                        "Grid Spacing",
                        settings.gridSpacingMm
                    ) {
                        settings = settings.copy(gridSpacingMm = it)
                        saveSettings()
                    }

                    3 -> {
                        canvasView.showDimensions = !canvasView.showDimensions
                        Toast.makeText(
                            this,
                            if (canvasView.showDimensions) {
                                "Dimensions visible"
                            } else {
                                "Dimensions hidden"
                            },
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }

    private fun editMeasurement(
        title: String,
        currentMm: Double,
        onSave: (Double) -> Unit
    ) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(currentMm.toString())
            hint = "Value in millimeters"
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("Enter value in millimeters (mm)")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val value = input.text.toString().toDoubleOrNull()
                if (value == null || value <= 0.0) {
                    Toast.makeText(
                        this,
                        "Please enter a valid positive value",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    onSave(value)
                    refreshStatus()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveSettings() {
        ConstructionSettingsStore.save(this, settings)
    }

    private fun refreshStatus() {
        val name = when (canvasView.activeTool) {
            DrawingTool.PEN -> "Pen"
            DrawingTool.LINE -> "Line"
            DrawingTool.RECTANGLE -> "Rectangle"
            DrawingTool.ERASER -> "Eraser"
            DrawingTool.PAN -> "Pan"
            DrawingTool.WALL -> "Wall"
            DrawingTool.ROOM -> "Room"
        }

        status.text =
            "Tool: $name  •  Unit: ${settings.unit.title}  •  " +
            "Wall: ${DimensionFormatter.format(settings.wallThicknessMm, settings.unit)}" +
            "  •  Zoom: ${canvasView.zoomPercent()}%"
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
