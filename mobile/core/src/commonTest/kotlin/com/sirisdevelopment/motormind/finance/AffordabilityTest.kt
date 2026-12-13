package com.sirisdevelopment.motormind.finance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class AffordabilityTest {
    @Test fun withinGuidelinesProducesNoWarnings() {
        val r = assessAffordability(AffordabilityInputs(6000.0, 450.0, 60, monthlyDebtPayments = 1500.0))
        assertTrue(r.withinGuidelines)
        assertEquals(0.075, r.paymentToIncome)
        assertEquals(0.325, r.debtToIncomeAfter)
        assertEquals(900.0, r.suggestedMaxPayment) // 15% of 6000
    }

    @Test fun warnsNeverThrowsOnPaymentDtiTermAndCeiling() {
        val r = assessAffordability(AffordabilityInputs(3000.0, 700.0, 84, monthlyDebtPayments = 900.0, paymentCeiling = 450.0))
        assertTrue(r.warnings.map { it.code }.containsAll(listOf("payment_to_income", "debt_to_income", "long_term", "over_ceiling")))
        // 43% of 3000 = 1290, minus 900 debt = 390; lower than the 450 ceiling and 450 (15%).
        assertEquals(390.0, r.suggestedMaxPayment)
    }

    @Test fun ratiosAreRoundedToFourPlaces() =
        assertEquals(0.2333, assessAffordability(AffordabilityInputs(3000.0, 700.0, 60)).paymentToIncome)

    @Test fun suggestedPaymentNeverGoesNegative() =
        assertEquals(0.0, assessAffordability(AffordabilityInputs(2000.0, 100.0, 36, monthlyDebtPayments = 1900.0)).suggestedMaxPayment)

    @Test fun rejectsZeroIncome() {
        val e = assertFailsWith<ArgumentError> { assessAffordability(AffordabilityInputs(0.0, 100.0, 36)) }
        assertEquals("monthlyGrossIncome", e.argName)
    }

    @Test fun policyAssumptionCarriesTheReviewedOnDate() {
        val a = assessAffordability(AffordabilityInputs(5000.0, 300.0, 48)).assumptions.single()
        assertEquals("affordability.policy", a.key)
        assertEquals(ASSUMPTIONS_REVIEWED_ON, a.asOf)
    }
}
