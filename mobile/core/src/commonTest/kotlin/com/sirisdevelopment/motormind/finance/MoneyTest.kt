package com.sirisdevelopment.motormind.finance

import kotlin.test.Test
import kotlin.test.assertEquals

/** The rounding has to match Dart's, or the two apps disagree by a cent. */
class MoneyTest {
    @Test fun halvesRoundAwayFromZeroLikeDart() {
        // Kotlin's round() would give 0.12 and -0.12 (half to even).
        assertEquals(0.13, roundCents(0.125))
        assertEquals(-0.13, roundCents(-0.125))
        assertEquals(3.0, roundTo(2.5, 0))
    }

    @Test fun fixedWritesWhatDartsToStringAsFixedWrites() {
        assertEquals("6.15", fixed(0.0615 * 100, 2))
        assertEquals("1000", fixed(1000.0, 0))
        assertEquals("0.07", fixed(0.07, 2))
        assertEquals("18000.00", fixed(18000.0, 2))
        assertEquals("-1.50", fixed(-1.5, 2))
        assertEquals("0", fixed(-0.2, 0))
    }
}
