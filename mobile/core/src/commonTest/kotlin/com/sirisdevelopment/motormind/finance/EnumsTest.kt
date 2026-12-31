package com.sirisdevelopment.motormind.finance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EnumsTest {
    @Test fun matchesANameRegardlessOfCaseAndWhitespace() {
        assertEquals(CreditBand.GOOD, enumByName(CreditBand.entries, "good"))
        assertEquals(CreditBand.GOOD, enumByName(CreditBand.entries, " Good "))
        assertEquals(FuelType.ELECTRIC, enumByName(FuelType.entries, "ELECTRIC"))
    }

    @Test fun nullForNullUnknownAndNonNames() {
        assertNull(enumByName(CreditBand.entries, null))
        assertNull(enumByName(CreditBand.entries, "platinum"))
        assertNull(enumByName(CreditBand.entries, 42))
        assertNull(enumByName(CreditBand.entries, mapOf("name" to "good")))
    }

    @Test fun requireReturnsTheMember() =
        assertEquals(VehicleClass.SUV, requireEnumByName(VehicleClass.entries, " SUV", "vehicle_class"))

    @Test fun requireRefusesWithTheArgumentNameAndChoices() {
        assertEquals(
            "vehicle_class must be one of car, suv, pickup, van",
            assertFailsWith<ArgumentError> { requireEnumByName(VehicleClass.entries, "boat", "vehicle_class") }.message,
        )
        val missing = assertFailsWith<ArgumentError> { requireEnumByName(VehicleClass.entries, null, "vehicle_class") }.message.orEmpty()
        assertTrue("vehicle_class is required" in missing && "car, suv, pickup, van" in missing)
    }
}
