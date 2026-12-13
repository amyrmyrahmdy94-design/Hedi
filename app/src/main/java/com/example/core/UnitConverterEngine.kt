package com.example.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sqrt

enum class UnitCategory(
    val id: String,
    val titleFa: String
) {
    LENGTH("length", "طول"),
    MASS("mass", "جرم"),
    TEMPERATURE("temperature", "دما"),
    TIME("time", "زمان"),
    AREA("area", "مساحت"),
    VOLUME("volume", "حجم"),
    SPEED("speed", "سرعت"),
    ENERGY("energy", "انرژی"),
    PRESSURE("pressure", "فشار"),
    ANGLE("angle", "زاویه"),
    DATA("data", "داده")
}

data class MeasurementUnit(
    val id: String,
    val nameFa: String,
    val symbol: String,
    val category: UnitCategory,
    /**
     * Multiplier to convert 1 unit of this measurement into the category's SI base unit.
     * Ignored for TEMPERATURE where exact affine formulas are used.
     */
    val factorToBase: Double
)

data class GpaCourseEntry(
    val id: Int,
    val name: String,
    val gradeText: String,
    val weightText: String
)

data class GpaSummary(
    val weightedAverage: Double,
    val totalWeight: Double,
    val validCourseCount: Int,
    val statusLabelFa: String
)

sealed class QuadraticSolution {
    data object InvalidAllZero : QuadraticSolution()
    data class LinearRoot(val x: Double) : QuadraticSolution()
    data class TwoRealRoots(val delta: Double, val x1: Double, val x2: Double, val vertexX: Double, val vertexY: Double) : QuadraticSolution()
    data class DoubleRealRoot(val delta: Double, val x: Double, val vertexX: Double, val vertexY: Double) : QuadraticSolution()
    data class ComplexRoots(val delta: Double, val realPart: Double, val imagPart: Double, val vertexX: Double, val vertexY: Double) : QuadraticSolution()
}

/**
 * Pure Kotlin unit converter and study mathematics engine for Hedi Bank's Study Calculator.
 */
object UnitConverterEngine {

    private val unitsByCategory: Map<UnitCategory, List<MeasurementUnit>> = mapOf(
        UnitCategory.LENGTH to listOf(
            MeasurementUnit("mm", "میلی‌متر", "mm", UnitCategory.LENGTH, 0.001),
            MeasurementUnit("cm", "سانتی‌متر", "cm", UnitCategory.LENGTH, 0.01),
            MeasurementUnit("m", "متر", "m", UnitCategory.LENGTH, 1.0),
            MeasurementUnit("km", "کیلومتر", "km", UnitCategory.LENGTH, 1000.0),
            MeasurementUnit("in", "اینچ", "in", UnitCategory.LENGTH, 0.0254),
            MeasurementUnit("ft", "فوت", "ft", UnitCategory.LENGTH, 0.3048),
            MeasurementUnit("yd", "یارد", "yd", UnitCategory.LENGTH, 0.9144),
            MeasurementUnit("mi", "مایل", "mi", UnitCategory.LENGTH, 1609.344)
        ),
        UnitCategory.MASS to listOf(
            MeasurementUnit("mg", "میلی‌گرم", "mg", UnitCategory.MASS, 1e-6),
            MeasurementUnit("g", "گرم", "g", UnitCategory.MASS, 0.001),
            MeasurementUnit("kg", "کیلوگرم", "kg", UnitCategory.MASS, 1.0),
            MeasurementUnit("t", "تُن متریک", "t", UnitCategory.MASS, 1000.0),
            MeasurementUnit("oz", "اونس", "oz", UnitCategory.MASS, 0.028349523125),
            MeasurementUnit("lb", "پوند", "lb", UnitCategory.MASS, 0.45359237)
        ),
        UnitCategory.TEMPERATURE to listOf(
            MeasurementUnit("c", "سلسیوس (سانتی‌گراد)", "°C", UnitCategory.TEMPERATURE, 1.0),
            MeasurementUnit("f", "فارنهایت", "°F", UnitCategory.TEMPERATURE, 1.0),
            MeasurementUnit("k", "کلوین", "K", UnitCategory.TEMPERATURE, 1.0)
        ),
        UnitCategory.TIME to listOf(
            MeasurementUnit("ms", "میلی‌ثانیه", "ms", UnitCategory.TIME, 0.001),
            MeasurementUnit("s", "ثانیه", "s", UnitCategory.TIME, 1.0),
            MeasurementUnit("min", "دقیقه", "min", UnitCategory.TIME, 60.0),
            MeasurementUnit("h", "ساعت", "h", UnitCategory.TIME, 3600.0),
            MeasurementUnit("d", "روز", "d", UnitCategory.TIME, 86400.0),
            MeasurementUnit("wk", "هفته", "wk", UnitCategory.TIME, 604800.0)
        ),
        UnitCategory.AREA to listOf(
            MeasurementUnit("mm2", "میلی‌متر مربع", "mm²", UnitCategory.AREA, 1e-6),
            MeasurementUnit("cm2", "سانتی‌متر مربع", "cm²", UnitCategory.AREA, 1e-4),
            MeasurementUnit("m2", "متر مربع", "m²", UnitCategory.AREA, 1.0),
            MeasurementUnit("ha", "هکتار", "ha", UnitCategory.AREA, 10_000.0),
            MeasurementUnit("km2", "کیلومتر مربع", "km²", UnitCategory.AREA, 1_000_000.0)
        ),
        UnitCategory.VOLUME to listOf(
            MeasurementUnit("ml", "میلی‌لیتر (سی‌سی)", "mL", UnitCategory.VOLUME, 0.001),
            MeasurementUnit("l", "لیتر", "L", UnitCategory.VOLUME, 1.0),
            MeasurementUnit("cm3", "سانتی‌متر مکعب", "cm³", UnitCategory.VOLUME, 0.001),
            MeasurementUnit("m3", "متر مکعب", "m³", UnitCategory.VOLUME, 1000.0),
            MeasurementUnit("gal", "گالن آمریکایی", "gal", UnitCategory.VOLUME, 3.785411784)
        ),
        UnitCategory.SPEED to listOf(
            MeasurementUnit("mps", "متر بر ثانیه", "m/s", UnitCategory.SPEED, 1.0),
            MeasurementUnit("kmh", "کیلومتر بر ساعت", "km/h", UnitCategory.SPEED, 1.0 / 3.6),
            MeasurementUnit("mph", "مایل بر ساعت", "mph", UnitCategory.SPEED, 0.44704),
            MeasurementUnit("kn", "گره دریایی", "kn", UnitCategory.SPEED, 0.514444444444)
        ),
        UnitCategory.ENERGY to listOf(
            MeasurementUnit("j", "ژول", "J", UnitCategory.ENERGY, 1.0),
            MeasurementUnit("kj", "کیلوژول", "kJ", UnitCategory.ENERGY, 1000.0),
            MeasurementUnit("cal", "کالری", "cal", UnitCategory.ENERGY, 4.184),
            MeasurementUnit("kcal", "کیلوکالری", "kcal", UnitCategory.ENERGY, 4184.0),
            MeasurementUnit("wh", "وات‌ساعت", "Wh", UnitCategory.ENERGY, 3600.0),
            MeasurementUnit("kwh", "کیلووات‌ساعت", "kWh", UnitCategory.ENERGY, 3_600_000.0),
            MeasurementUnit("ev", "الکترون‌ولت", "eV", UnitCategory.ENERGY, 1.602176634e-19)
        ),
        UnitCategory.PRESSURE to listOf(
            MeasurementUnit("pa", "پاسکال", "Pa", UnitCategory.PRESSURE, 1.0),
            MeasurementUnit("kpa", "کیلوپاسکال", "kPa", UnitCategory.PRESSURE, 1000.0),
            MeasurementUnit("bar", "بار", "bar", UnitCategory.PRESSURE, 100_000.0),
            MeasurementUnit("atm", "اتمسفر", "atm", UnitCategory.PRESSURE, 101_325.0),
            MeasurementUnit("mmhg", "میلی‌متر جیوه", "mmHg", UnitCategory.PRESSURE, 133.322387415)
        ),
        UnitCategory.ANGLE to listOf(
            MeasurementUnit("deg", "درجه", "°", UnitCategory.ANGLE, 1.0),
            MeasurementUnit("rad", "رادیان", "rad", UnitCategory.ANGLE, 180.0 / PI),
            MeasurementUnit("grad", "گراد", "grad", UnitCategory.ANGLE, 0.9)
        ),
        UnitCategory.DATA to listOf(
            MeasurementUnit("bit", "بیت", "b", UnitCategory.DATA, 0.125),
            MeasurementUnit("byte", "بایت", "B", UnitCategory.DATA, 1.0),
            MeasurementUnit("kb", "کیلوبایت", "KB", UnitCategory.DATA, 1024.0),
            MeasurementUnit("mb", "مگابایت", "MB", UnitCategory.DATA, 1024.0 * 1024.0),
            MeasurementUnit("gb", "گیگابایت", "GB", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0),
            MeasurementUnit("tb", "ترابایت", "TB", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0 * 1024.0)
        )
    )

    fun unitsFor(category: UnitCategory): List<MeasurementUnit> =
        unitsByCategory[category].orEmpty()

    fun defaultPair(category: UnitCategory): Pair<MeasurementUnit, MeasurementUnit> {
        val list = unitsFor(category)
        return when (category) {
            UnitCategory.LENGTH -> list.first { it.id == "m" } to list.first { it.id == "cm" }
            UnitCategory.MASS -> list.first { it.id == "kg" } to list.first { it.id == "g" }
            UnitCategory.TEMPERATURE -> list.first { it.id == "c" } to list.first { it.id == "f" }
            UnitCategory.TIME -> list.first { it.id == "h" } to list.first { it.id == "min" }
            UnitCategory.AREA -> list.first { it.id == "m2" } to list.first { it.id == "cm2" }
            UnitCategory.VOLUME -> list.first { it.id == "l" } to list.first { it.id == "ml" }
            UnitCategory.SPEED -> list.first { it.id == "kmh" } to list.first { it.id == "mps" }
            UnitCategory.ENERGY -> list.first { it.id == "kj" } to list.first { it.id == "kcal" }
            UnitCategory.PRESSURE -> list.first { it.id == "atm" } to list.first { it.id == "kpa" }
            UnitCategory.ANGLE -> list.first { it.id == "deg" } to list.first { it.id == "rad" }
            UnitCategory.DATA -> list.first { it.id == "gb" } to list.first { it.id == "mb" }
        }
    }

    fun convert(value: Double, from: MeasurementUnit, to: MeasurementUnit): Double {
        if (from.id == to.id) return value
        if (from.category != to.category) {
            throw IllegalArgumentException("واحدها هم‌دسته نیستند")
        }
        if (from.category == UnitCategory.TEMPERATURE) {
            return convertTemperature(value, from.id, to.id)
        }
        val baseValue = value * from.factorToBase
        val result = baseValue / to.factorToBase
        return if (abs(result) < 1e-13) 0.0 else result
    }

    fun convertToAll(value: Double, from: MeasurementUnit): List<Pair<MeasurementUnit, Double>> {
        return unitsFor(from.category).map { target ->
            target to convert(value, from, target)
        }
    }

    fun formulaHint(from: MeasurementUnit, to: MeasurementUnit, usePersianDigits: Boolean): String {
        if (from.id == to.id) {
            val oneStr = if (usePersianDigits) "۱" else "1"
            return "$oneStr ${from.nameFa} = $oneStr ${to.nameFa}"
        }
        if (from.category == UnitCategory.TEMPERATURE) {
            val raw = when ("${from.id}_${to.id}") {
                "c_f" -> "°F = (°C × 1.8) + 32"
                "f_c" -> "°C = (°F − 32) ÷ 1.8"
                "c_k" -> "K = °C + 273.15"
                "k_c" -> "°C = K − 273.15"
                "f_k" -> "K = (°F − 32) × 5/9 + 273.15"
                "k_f" -> "°F = (K − 273.15) × 1.8 + 32"
                else -> ""
            }
            return if (usePersianDigits) PersianFormatters.toPersianDigits(raw) else raw
        }
        val oneUnitConverted = convert(1.0, from, to)
        val formattedRatio = ProCalculatorEngine.formatResult(oneUnitConverted, usePersianDigits)
        val oneStr = if (usePersianDigits) "۱" else "1"
        return "$oneStr ${from.nameFa} = $formattedRatio ${to.nameFa}"
    }

    private fun convertTemperature(value: Double, fromId: String, toId: String): Double {
        val celsius = when (fromId) {
            "c" -> value
            "f" -> (value - 32.0) * 5.0 / 9.0
            "k" -> value - 273.15
            else -> value
        }
        val out = when (toId) {
            "c" -> celsius
            "f" -> celsius * 9.0 / 5.0 + 32.0
            "k" -> celsius + 273.15
            else -> celsius
        }
        return if (abs(out) < 1e-12) 0.0 else out
    }

    // --- Study Math Helpers (GPA & Quadratic Solver) ---

    fun calculateWeightedGpa(courses: List<GpaCourseEntry>): GpaSummary {
        var weightedSum = 0.0
        var totalWeight = 0.0
        var count = 0

        for (c in courses) {
            val grade = PersianFormatters.toEnglishDigits(c.gradeText).trim().toDoubleOrNull()
            val weight = PersianFormatters.toEnglishDigits(c.weightText).trim().toDoubleOrNull()
            if (grade != null && weight != null && grade in 0.0..20.0 && weight > 0.0) {
                weightedSum += grade * weight
                totalWeight += weight
                count++
            }
        }

        val avg = if (totalWeight > 0.0) weightedSum / totalWeight else 0.0
        val status = when {
            count == 0 -> "نمره دروس را وارد کنید"
            avg >= 18.0 -> "عالی (ممتاز)"
            avg >= 16.0 -> "خیلی خوب"
            avg >= 14.0 -> "خوب"
            avg >= 12.0 -> "قابل قبول"
            else -> "نیاز به تلاش بیشتر"
        }
        return GpaSummary(
            weightedAverage = avg,
            totalWeight = totalWeight,
            validCourseCount = count,
            statusLabelFa = status
        )
    }

    fun solveQuadratic(a: Double, b: Double, c: Double): QuadraticSolution {
        if (abs(a) < 1e-12) {
            if (abs(b) < 1e-12) return QuadraticSolution.InvalidAllZero
            val x = -c / b
            return QuadraticSolution.LinearRoot(if (abs(x) < 1e-12) 0.0 else x)
        }
        val delta = b * b - 4.0 * a * c
        val vx = -b / (2.0 * a)
        val vy = a * vx * vx + b * vx + c
        val cleanVx = if (abs(vx) < 1e-12) 0.0 else vx
        val cleanVy = if (abs(vy) < 1e-12) 0.0 else vy

        return when {
            delta > 1e-12 -> {
                val sqrtD = sqrt(delta)
                val x1 = (-b + sqrtD) / (2.0 * a)
                val x2 = (-b - sqrtD) / (2.0 * a)
                QuadraticSolution.TwoRealRoots(
                    delta = delta,
                    x1 = if (abs(x1) < 1e-12) 0.0 else x1,
                    x2 = if (abs(x2) < 1e-12) 0.0 else x2,
                    vertexX = cleanVx,
                    vertexY = cleanVy
                )
            }
            abs(delta) <= 1e-12 -> {
                QuadraticSolution.DoubleRealRoot(
                    delta = 0.0,
                    x = cleanVx,
                    vertexX = cleanVx,
                    vertexY = cleanVy
                )
            }
            else -> {
                val realPart = cleanVx
                val imagPart = sqrt(-delta) / abs(2.0 * a)
                QuadraticSolution.ComplexRoots(
                    delta = delta,
                    realPart = realPart,
                    imagPart = imagPart,
                    vertexX = cleanVx,
                    vertexY = cleanVy
                )
            }
        }
    }
}
