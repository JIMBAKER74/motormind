package com.sirisdevelopment.motormind.finance

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow

/*
 * Rounding helpers shared by every calculator in this package.
 *
 * Public, not private to each calculator, because code that composes results
 * (tool handlers, derived figures in the UI, tests) must round exactly the way
 * the package does; otherwise the narration guard sees a cent of drift and
 * reads it as a hallucination.
 *
 * Kotlin's `round` rounds halves to even; Dart's `round`, which the Flutter app
 * uses, rounds halves away from zero. These helpers match Dart, so both apps
 * produce the same cents for the same inputs.
 */

/** [value] rounded to the nearest whole number, halves away from zero. */
internal fun roundHalfAway(value: Double): Double =
    if (value >= 0) floor(value + 0.5) else ceil(value - 0.5)

/** Rounds [value] to the nearest cent, halves away from zero. */
fun roundCents(value: Double): Double = roundHalfAway(value * 100) / 100

/**
 * Rounds [value] to [places] decimal places, halves away from zero;
 * `roundTo(x, 2)` is [roundCents]. Used for ratios such as payment-to-income,
 * where four places keep a percentage accurate to a hundredth of a point.
 */
fun roundTo(value: Double, places: Int): Double {
    val scale = 10.0.pow(places)
    return roundHalfAway(value * scale) / scale
}

/**
 * [value] with exactly [places] decimals, as Dart's `toStringAsFixed` writes it
 * (`fixed(6.15, 2)` is `"6.15"`, `fixed(1000.0, 0)` is `"1000"`). Kotlin common
 * code has no `String.format`.
 */
fun fixed(value: Double, places: Int): String {
    val scale = 10.0.pow(places)
    val scaled = roundHalfAway(abs(value) * scale).toLong()
    val factor = scale.toLong()
    val whole = scaled / factor
    val sign = if (value < 0 && scaled != 0L) "-" else ""
    if (places == 0) return "$sign$whole"
    val fraction = (scaled % factor).toString().padStart(places, '0')
    return "$sign$whole.$fraction"
}
