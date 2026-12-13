package com.constructionmapdesigner.app.utils

object UnitConverter {
    fun feetToMeters(feet: Double): Double = feet * 0.3048
    fun metersToFeet(meters: Double): Double = meters / 0.3048
    fun inchesToFeet(inches: Double): Double = inches / 12.0
}
