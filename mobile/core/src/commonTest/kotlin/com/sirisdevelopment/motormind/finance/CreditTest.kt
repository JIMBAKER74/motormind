package com.sirisdevelopment.motormind.finance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CreditTest {
    @Test fun mapsAScoreToItsBandAtTheBoundaries() {
        mapOf(
            850 to CreditBand.EXCELLENT, 781 to CreditBand.EXCELLENT, 780 to CreditBand.GOOD,
            661 to CreditBand.GOOD, 660 to CreditBand.FAIR, 601 to CreditBand.FAIR,
            600 to CreditBand.POOR, 501 to CreditBand.POOR, 500 to CreditBand.REBUILDING,
        ).forEach { (score, band) -> assertEquals(band, creditBandForScore(score), "score $score") }
    }

    @Test fun clampsScoresOutsideTheBands() {
        assertEquals(CreditBand.REBUILDING, creditBandForScore(0))
        assertEquals(CreditBand.REBUILDING, creditBandForScore(299))
        assertEquals(CreditBand.EXCELLENT, creditBandForScore(851))
        assertEquals(CreditBand.EXCELLENT, creditBandForScore(999))
    }

    @Test fun parseIgnoresCaseAndWhitespace() = assertEquals(CreditBand.GOOD, CreditBand.parse(" Good "))

    @Test fun parseRejectsAnUnknownBand() {
        assertFailsWith<ArgumentError> { CreditBand.parse("prime") }
    }

    @Test fun defaultTableIsIllustrativeSourcedAndRoundTrips() {
        assertTrue(defaultAprTable.illustrative)
        assertTrue("Experian" in defaultAprTable.source)
        val back = AprTable.fromJson(defaultAprTable.toJson())
        assertEquals(0.1393, back.aprFor(CreditBand.FAIR, isNew = false))
        val a = back.assumptionFor(CreditBand.GOOD, isNew = true)
        assertEquals("apr.new.good", a.key)
        assertEquals("6.15%", a.value)
        assertTrue(a.illustrative)
    }

    @Test fun coversEveryBand() = CreditBand.entries.forEach { assertTrue(it in defaultAprTable.rates) }

    @Test fun ratesRiseAsCreditFallsAndUsedIsNeverBelowNew() {
        val bands = CreditBand.entries
        for (i in 1 until bands.size) {
            assertTrue(defaultAprTable.aprFor(bands[i], true) > defaultAprTable.aprFor(bands[i - 1], true))
        }
        defaultAprTable.rates.values.forEach { assertTrue(it.usedVehicle >= it.newVehicle) }
    }

    @Test fun fromJsonRejectsAMissingBandByName() {
        val json = defaultAprTable.toJson()
        val rates = (json["rates"] as Map<*, *>).filterKeys { it != "poor" }
        val e = assertFailsWith<FormatError> { AprTable.fromJson(json + ("rates" to rates)) }
        assertTrue("poor" in e.message.orEmpty())
    }
}
