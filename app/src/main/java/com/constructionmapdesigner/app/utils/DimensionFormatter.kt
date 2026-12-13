package com.constructionmapdesigner.app.utils

import java.util.Locale
import kotlin.math.abs

object DimensionFormatter {

    fun fromMillimeters(
        millimeters: Double,
        unit: LengthUnit
    ): Double {
        return millimeters / unit.millimetersPerUnit
    }

    fun format(
        millimeters: Double,
        unit: LengthUnit,
        decimals: Int = 2
    ): String {
        val value = fromMillimeters(millimeters, unit)
        val pattern = "%.${decimals}f"
        return String.format(Locale.US, pattern, value) + " " + symbol(unit)
    }

    fun symbol(unit: LengthUnit): String {
        return when (unit) {
            LengthUnit.MILLIMETER -> "mm"
            LengthUnit.CENTIMETER -> "cm"
            LengthUnit.METER -> "m"
            LengthUnit.INCH -> "in"
            LengthUnit.FEET -> "ft"
        }
    }

    fun areaFromSquareMillimeters(
        squareMillimeters: Double,
        unit: LengthUnit
    ): Double {
        val factor = unit.millimetersPerUnit
        return squareMillimeters / (factor * factor)
    }

    fun formatArea(
        squareMillimeters: Double,
        unit: LengthUnit
    ): String {
        val value = areaFromSquareMillimeters(squareMillimeters, unit)
        return String.format(Locale.US, "%.2f", value) +
            " " + symbol(unit) + "²"
    }

    fun positive(value: Double): Double = abs(value)
}
