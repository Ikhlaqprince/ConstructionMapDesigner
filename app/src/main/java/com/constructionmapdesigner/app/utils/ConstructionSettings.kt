package com.constructionmapdesigner.app.utils

import android.content.Context

enum class LengthUnit(
    val title: String,
    val millimetersPerUnit: Double
) {
    MILLIMETER("Millimeters (mm)", 1.0),
    CENTIMETER("Centimeters (cm)", 10.0),
    METER("Meters (m)", 1000.0),
    INCH("Inches (in)", 25.4),
    FEET("Feet (ft)", 304.8);

    companion object {
        fun fromName(value: String?): LengthUnit {
            return entries.firstOrNull { it.name == value } ?: FEET
        }
    }
}

data class ConstructionSettings(
    val unit: LengthUnit = LengthUnit.FEET,
    val wallThicknessMm: Double = 228.6,
    val floorHeightMm: Double = 150.0,
    val ceilingHeightMm: Double = 3048.0,
    val gridSpacingMm: Double = 100.0,
    val drawingScale: Double = 1.0
)

object ConstructionSettingsStore {
    private const val PREFS = "construction_drawing_settings"

    fun load(context: Context): ConstructionSettings {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        return ConstructionSettings(
            unit = LengthUnit.fromName(p.getString("unit", "FEET")),
            wallThicknessMm = p.getFloat("wall_thickness", 228.6f).toDouble(),
            floorHeightMm = p.getFloat("floor_height", 150f).toDouble(),
            ceilingHeightMm = p.getFloat("ceiling_height", 3048f).toDouble(),
            gridSpacingMm = p.getFloat("grid_spacing", 100f).toDouble(),
            drawingScale = p.getFloat("drawing_scale", 1f).toDouble()
        )
    }

    fun save(context: Context, settings: ConstructionSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("unit", settings.unit.name)
            .putFloat("wall_thickness", settings.wallThicknessMm.toFloat())
            .putFloat("floor_height", settings.floorHeightMm.toFloat())
            .putFloat("ceiling_height", settings.ceilingHeightMm.toFloat())
            .putFloat("grid_spacing", settings.gridSpacingMm.toFloat())
            .putFloat("drawing_scale", settings.drawingScale.toFloat())
            .apply()
    }
}
