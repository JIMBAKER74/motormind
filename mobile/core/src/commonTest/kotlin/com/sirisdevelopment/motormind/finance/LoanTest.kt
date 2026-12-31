package com.sirisdevelopment.motormind.finance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class LoanTest {
    @Test fun textbookExample() = assertEquals(483.32, monthlyPayment(25000.0, 0.06, 60))

    @Test fun zeroAprIsStraightDivision() = assertEquals(500.0, monthlyPayment(12000.0, 0.0, 24))

    @Test fun zeroPrincipalIsZero() = assertEquals(0.0, monthlyPayment(0.0, 0.07, 36))

    @Test fun rejectsAPercentagePassedAsAWholeNumber() {
        assertFailsWith<ArgumentError> { monthlyPayment(1.0, 6.0, 12) }
    }

    @Test fun rejectsANonPositiveTerm() {
        assertFailsWith<ArgumentError> { monthlyPayment(1.0, 0.06, 0) }
    }

    @Test fun namesThePrincipalInItsError() {
        assertEquals("principal", assertFailsWith<ArgumentError> { monthlyPayment(-1.0, 0.06, 12) }.argName)
    }

    @Test fun maxPrincipalInvertsARoundedPaymentToTheCentBelow() {
        val p = maxPrincipal(483.32, 0.06, 60)
        assertEquals(24999.99, p)
        assertTrue(monthlyPayment(p, 0.06, 60) <= 483.32)
    }

    @Test fun maxPrincipalAtZeroApr() = assertEquals(12000.0, maxPrincipal(500.0, 0.0, 24))

    @Test fun namesThePaymentInItsError() {
        assertEquals("payment", assertFailsWith<ArgumentError> { maxPrincipal(-1.0, 0.06, 12) }.argName)
    }

    @Test fun scheduleEndsAtZeroAndSumsToTheLoan() {
        val rows = amortizationSchedule(25000.0, 0.06, 60)
        assertEquals(60, rows.size)
        assertEquals(0.0, rows.last().balance)
        assertEquals(25000.0, rows.sumOf { it.principal }, 0.01)
    }

    @Test fun firstPeriodInterestIsPrincipalTimesMonthlyRate() {
        val rows = amortizationSchedule(25000.0, 0.06, 60)
        assertEquals(125.0, rows.first().interest)
        assertEquals(358.32, rows.first().principal, 0.01)
    }

    @Test fun stopsEarlyWhenTheRoundedPaymentPaysOff() {
        // 1.00 over 120 months rounds to a 0.01 payment, which clears the balance in 100.
        val rows = amortizationSchedule(1.0, 0.0, 120)
        assertEquals(100, rows.size)
        assertEquals(0.0, rows.last().balance)
        assertEquals(1.0, rows.sumOf { it.principal }, 0.001)
    }

    @Test fun financeChargeIsTotalPaidMinusPrincipal() {
        val s = summarizeLoan(25000.0, 0.06, 60, aprAssumption)
        assertEquals(483.32, s.monthlyPayment)
        assertEquals(28999.23, s.totalOfPayments)
        assertEquals(3999.23, s.financeCharge)
        assertEquals(60, s.schedule.size)
        assertEquals(25000.0, (s.toJson()["inputs"] as Map<*, *>)["principal"])
        assertEquals(1, s.assumptions.size)
    }
}
