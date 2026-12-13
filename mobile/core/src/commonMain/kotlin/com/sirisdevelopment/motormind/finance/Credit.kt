package com.sirisdevelopment.motormind.finance

/**
 * Credit bands shown to the person. Score ranges follow the VantageScore tiers
 * used in auto-finance reporting, relabeled in plain language.
 */
enum class CreditBand(
    /** Lowest score in the band, inclusive. */
    val minScore: Int,
    /** Highest score in the band, inclusive. */
    val maxScore: Int,
    /** Plain-language name shown in place of the industry tier name. */
    val label: String,
) {
    /** Super-prime scores. */
    EXCELLENT(781, 850, "Excellent"),

    /** Prime scores. */
    GOOD(661, 780, "Good"),

    /** Near-prime scores. */
    FAIR(601, 660, "Fair"),

    /** Subprime scores. */
    POOR(501, 600, "Poor"),

    /** Deep-subprime scores. */
    REBUILDING(300, 500, "Rebuilding");

    companion object {
        /** Parses a band name as a tool call or profile writes it; throws [ArgumentError]. */
        fun parse(value: String): CreditBand = requireEnumByName(entries, value, "credit band")
    }
}

/**
 * Maps a numeric score to a band; scores outside the bands are clamped into
 * range, with the bounds taken from the bands themselves.
 */
fun creditBandForScore(score: Int): CreditBand {
    val lowest = CreditBand.entries.minOf { it.minScore }
    val highest = CreditBand.entries.maxOf { it.maxScore }
    val clamped = score.coerceIn(lowest, highest)
    return CreditBand.entries.first { clamped in it.minScore..it.maxScore }
}

/** Illustrative APRs for one band, as fractions. */
data class AprRates(
    /** APR for a new vehicle (0.0441 for 4.41%). */
    val newVehicle: Double,
    /** APR for a used vehicle. */
    val usedVehicle: Double,
) {
    /** [newVehicle] or [usedVehicle] by condition. */
    fun forCondition(isNew: Boolean): Double = if (isNew) newVehicle else usedVehicle

    /** `{"new": ..., "used": ...}`, the layout of the bundled table. */
    fun toJson(): Map<String, Any?> = mapOf("new" to newVehicle, "used" to usedVehicle)

    companion object {
        /** Reads a rate pair back from the layout [toJson] writes. */
        fun fromJson(json: Map<String, Any?>): AprRates =
            AprRates((json["new"] as Number).toDouble(), (json["used"] as Number).toDouble())
    }
}

/**
 * A dated, sourced table of illustrative APRs by credit band; shown with its
 * `asOf` date beside every rate. Nothing here is a quote.
 */
data class AprTable(
    /** Where the rates came from, shown beside them. */
    val source: String,
    /** ISO-8601 date the rates were last verified. */
    val asOf: String,
    /** Rates by band; complete for anything built by [fromJson]. */
    val rates: Map<CreditBand, AprRates>,
    /** True when the rates are averages rather than quotes. */
    val illustrative: Boolean = true,
) {
    /** The APR for [band], new or used; throws for a hand-built incomplete table. */
    fun aprFor(band: CreditBand, isNew: Boolean): Double =
        (rates[band] ?: error("no rate for ${band.wireName}")).forCondition(isNew)

    /** The [Assumption] documenting the rate [aprFor] returns. */
    fun assumptionFor(band: CreditBand, isNew: Boolean): Assumption {
        val apr = aprFor(band, isNew)
        val condition = if (isNew) "new" else "used"
        return Assumption(
            key = "apr.$condition.${band.wireName}",
            description = "Illustrative APR for a ${band.label.lowercase()} credit band on a $condition vehicle. " +
                "Your actual rate depends on the lender, the vehicle and your full credit file.",
            value = "${fixed(apr * 100, 2)}%",
            source = source,
            asOf = asOf,
            illustrative = illustrative,
        )
    }

    /** The bundled JSON layout, keyed by band name. */
    fun toJson(): Map<String, Any?> = mapOf(
        "source" to source,
        "asOf" to asOf,
        "illustrative" to illustrative,
        "rates" to rates.entries.associate { (band, r) -> band.wireName to r.toJson() },
    )

    companion object {
        /**
         * Reads a table from the layout [toJson] writes; throws [FormatError]
         * naming the missing bands, so a bad file fails at load time.
         */
        @Suppress("UNCHECKED_CAST")
        fun fromJson(json: Map<String, Any?>): AprTable {
            val raw = json["rates"] as Map<String, Any?>
            val rates = raw.entries.associate { (k, v) -> CreditBand.parse(k) to AprRates.fromJson(v as Map<String, Any?>) }
            val missing = CreditBand.entries.filter { it !in rates }
            if (missing.isNotEmpty()) {
                throw FormatError("APR table is missing rates for: ${missing.joinToString(", ") { it.wireName }}")
            }
            return AprTable(
                source = json["source"] as String,
                asOf = json["asOf"] as String,
                illustrative = json["illustrative"] as Boolean? ?: true,
                rates = rates,
            )
        }
    }
}

/**
 * Average APRs by credit tier from Experian's State of the Automotive Finance
 * Market, Q2 2026, as transcribed by the project owner on 2026-10-04. Averages,
 * not quotes: labeled illustrative in every result.
 */
val defaultAprTable: AprTable = AprTable(
    source = "Experian State of the Automotive Finance Market, Q2 2026 (averages by tier)",
    asOf = "2026-06-30",
    rates = mapOf(
        CreditBand.EXCELLENT to AprRates(0.0441, 0.0629),
        CreditBand.GOOD to AprRates(0.0615, 0.0881),
        CreditBand.FAIR to AprRates(0.0971, 0.1393),
        CreditBand.POOR to AprRates(0.1352, 0.1910),
        CreditBand.REBUILDING to AprRates(0.1611, 0.2162),
    ),
)
