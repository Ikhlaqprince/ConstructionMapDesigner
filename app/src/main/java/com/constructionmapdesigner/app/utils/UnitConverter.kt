package com.constructionmapdesigner.app.utils

object UnitConverter {

    fun convert(
        value: Double,
        from: LengthUnit,
        to: LengthUnit
    ): Double {
        val millimeters = value * from.millimetersPerUnit
        return millimeters / to.millimetersPerUnit
    }

    fun toMillimeters(value: Double, unit: LengthUnit): Double {
        return value * unit.millimetersPerUnit
    }

    fun fromMillimeters(value: Double, unit: LengthUnit): Double {
        return value / unit.millimetersPerUnit
    }

    fun feetToMeters(feet: Double): Double = feet * 0.3048
    fun metersToFeet(meters: Double): Double = meters / 0.3048
    fun inchesToFeet(inches: Double): Double = inches / 12.0
    fun feetToInches(feet: Double): Double = feet * 12.0
    fun inchesToMillimeters(inches: Double): Double = inches * 25.4
    fun millimetersToInches(mm: Double): Double = mm / 25.4
    fun centimetersToMeters(cm: Double): Double = cm / 100.0
    fun metersToCentimeters(m: Double): Double = m * 100.0
}
