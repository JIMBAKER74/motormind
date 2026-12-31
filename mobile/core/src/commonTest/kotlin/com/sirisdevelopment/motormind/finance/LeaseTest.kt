package com.sirisdevelopment.motormind.finance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class LeaseTest {
    private val worked = LeaseInputs(30000.0, 18000.0, 0.00125, 36)

    @Test fun workedExample() {
        val e = estimateLease(worked, moneyFactorAssumption)
        assertEquals(333.33, e.depreciationCharge)
        assertEquals(60.0, e.rentCharge)
        assertEquals(393.33, e.basePayment)
        assertEquals(393.33, e.monthlyPayment)
        assertEquals(0.03, e.aprEquivalent, 1e-9)
    }

    @Test fun capReductionAndMonthlyTax() {
        val e = estimateLease(worked.copy(capReduction = 3000.0, salesTaxRate = 0.07), moneyFactorAssumption)
        assertEquals(27000.0, e.adjustedCapCost)
        assertEquals(250.0, e.depreciationCharge)
        assertEquals(56.25, e.rentCharge)
        assertEquals(21.44, e.monthlyTax, 0.01)
        assertEquals(327.69, e.monthlyPayment, 0.01)
    }

    @Test fun carriesTheMoneyFactorAndResidualAssumptionsInOrder() {
        val e = estimateLease(worked, moneyFactorAssumption)
        assertEquals(listOf("lease.mf", "lease.residual"), e.assumptions.map { it.key })
        assertFalse(e.assumptions.last().illustrative)
        assertEquals(ASSUMPTIONS_REVIEWED_ON, e.assumptions.last().asOf)
    }

    @Test fun rejectsAnAprPassedAsAMoneyFactor() {
        assertFailsWith<ArgumentError> { estimateLease(worked.copy(moneyFactor = 0.06), moneyFactorAssumption) }
    }

    @Test fun moneyFactorConversionsRoundTrip() {
        assertEquals(0.06, moneyFactorToApr(0.0025), 1e-12)
        assertEquals(0.0025, aprToMoneyFactor(0.06), 1e-12)
    }
}
