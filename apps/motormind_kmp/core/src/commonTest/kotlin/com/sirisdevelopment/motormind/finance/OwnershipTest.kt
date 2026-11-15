package com.sirisdevelopment.motormind.finance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class OwnershipTest {
    @Test fun fiveYearEstimateIsTheSumOfItsParts() {
        val e = estimateOwnership(OwnershipInputs(VehicleClass.SUV, 28000.0, 12000, FuelType.GASOLINE, 25.0, salesTaxRate = 0.07))
        assertEquals(5, e.years)
        assertEquals(8400.0, e.fuelOrEnergy) // 60000 miles / 25 mpg * 3.50
        assertEquals(9500.0, e.insurance)
        assertEquals(28000 * 0.55, e.depreciation, 0.01)
        assertEquals(28000 * 0.07 + 750, e.taxesAndFees, 0.01)
        assertEquals(e.depreciation + e.fuelOrEnergy + e.insurance + e.maintenance + e.taxesAndFees, e.total, 0.01)
        assertEquals(e.total / 60, e.perMonth, 0.01)
        assertTrue(e.assumptions.all { it.illustrative })
    }

    @Test fun usedDepreciatesLessInDollarsThanTheSamePriceNew() {
        val base = OwnershipInputs(VehicleClass.CAR, 20000.0, 10000, FuelType.HYBRID, 45.0)
        val newer = estimateOwnership(base)
        val older = estimateOwnership(base.copy(vehicleAgeYears = 4))
        assertTrue(older.depreciation < newer.depreciation)
        assertTrue(older.maintenance > newer.maintenance)
    }

    @Test fun electricUsesMilesPerKwhAndElectricityPrice() {
        val e = estimateOwnership(OwnershipInputs(VehicleClass.CAR, 35000.0, 10000, FuelType.ELECTRIC, 4.0, years = 1, electricityPerKwh = 0.20))
        assertEquals(500.0, e.fuelOrEnergy) // 10000 / 4 * 0.20
        assertEquals(e.total / 12, e.perMonth, 0.01)
    }

    @Test fun aWindowPastTheTablesReusesTheLastYear() {
        val e = estimateOwnership(OwnershipInputs(VehicleClass.CAR, 20000.0, 10000, FuelType.GASOLINE, 30.0, years = 12))
        assertEquals(12, e.years)
        assertEquals(20000 * 0.75, e.depreciation, 0.01)
        assertEquals(OwnershipTables.maintenanceByAge.sum() + 2000 * 2, e.maintenance, 0.01)
        assertEquals(1900.0 * 12, e.insurance)
        assertEquals(e.total / 144, e.perMonth, 0.01)
    }

    @Test fun rejectsANonPositiveWindow() {
        assertFailsWith<ArgumentError> {
            estimateOwnership(OwnershipInputs(VehicleClass.CAR, 20000.0, 10000, FuelType.GASOLINE, 30.0, years = 0))
        }
    }
}
