package com.sirisdevelopment.motormind.finance

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TradeAndDealTest {
    private fun underwater() = tradeEquity(6200.0, 8000.0, tradeValueAssumption)
    private fun ownedOutright() = tradeEquity(10000.0, 0.0, tradeValueAssumption)

    @Test fun negativeEquityIsSurfacedNotHidden() {
        val t = underwater()
        assertEquals(-1800.0, t.equity)
        assertTrue(t.isNegative)
        assertEquals(1800.0, t.shortfall)
        assertEquals(true, t.outputsToJson()["isNegative"])
    }

    @Test fun positiveEquityHasNoShortfall() {
        val t = tradeEquity(10000.0, 4000.0, tradeValueAssumption)
        assertEquals(6000.0, t.equity)
        assertEquals(0.0, t.shortfall)
    }

    @Test fun rollsNegativeEquityIntoTheLoanByDefault() {
        val e = estimateDeal(DealInputs(20000.0, 0.06, 60, salesTaxRate = 0.07, fees = 500.0, downPayment = 1000.0, trade = underwater()), aprAssumption)
        assertEquals(1400.0, e.salesTax)
        assertEquals(1800.0, e.negativeEquityFinanced)
        assertEquals(0.0, e.tradeEquityApplied)
        assertEquals(22700.0, e.amountFinanced) // 20000 + 1400 + 500 - 1000 + 1800
        assertEquals(1000.0, e.cashDueAtSigning)
        assertEquals(0.0, e.cashBack)
        assertEquals(monthlyPayment(22700.0, 0.06, 60), e.monthlyPayment)
        assertEquals(e.cashDueAtSigning + e.totalOfPayments, e.totalCost, 0.01)
        assertTrue(e.assumptions.map { it.key }.containsAll(listOf("apr.test", "tax.rate", "fees.total", "trade.value")))
    }

    @Test fun paysNegativeEquityInCashWhenNotRolled() {
        val e = estimateDeal(DealInputs(20000.0, 0.06, 60, downPayment = 1000.0, rollNegativeEquity = false, trade = underwater()), aprAssumption)
        assertEquals(19000.0, e.amountFinanced)
        assertEquals(2800.0, e.cashDueAtSigning)
        assertEquals(0.0, e.negativeEquityFinanced)
    }

    @Test fun appliesPositiveEquityAndTheTradeTaxCredit() {
        val trade = tradeEquity(10000.0, 4000.0, tradeValueAssumption)
        val e = estimateDeal(DealInputs(30000.0, 0.05, 48, salesTaxRate = 0.06, taxCreditForTrade = true, trade = trade), aprAssumption)
        assertEquals(1200.0, e.salesTax) // 6% of (30000 - 10000)
        assertEquals(6000.0, e.tradeEquityApplied)
        assertEquals(25200.0, e.amountFinanced)
    }

    @Test fun neverFinancesANegativeAmount() {
        val e = estimateDeal(DealInputs(5000.0, 0.05, 36, downPayment = 6000.0), aprAssumption)
        assertEquals(0.0, e.amountFinanced)
        assertEquals(0.0, e.monthlyPayment)
        assertEquals(5000.0, e.cashDueAtSigning)
        assertEquals(0.0, e.cashBack)
    }

    @Test fun equityBeyondTheDealIsCashBack() {
        val e = estimateDeal(DealInputs(5000.0, 0.05, 36, trade = ownedOutright()), aprAssumption)
        assertEquals(0.0, e.amountFinanced)
        assertEquals(0.0, e.cashDueAtSigning)
        assertEquals(5000.0, e.cashBack)
        assertEquals(5000.0, e.tradeEquityApplied)
        assertEquals(0.0, e.totalCost)
    }

    @Test fun surplusComesOutOfTheDownPaymentFirst() {
        val e = estimateDeal(DealInputs(5000.0, 0.05, 36, downPayment = 1000.0, trade = ownedOutright()), aprAssumption)
        assertEquals(0.0, e.amountFinanced)
        assertEquals(0.0, e.cashDueAtSigning)
        assertEquals(5000.0, e.cashBack)
        assertEquals(5000.0, e.tradeEquityApplied)
    }

    @Test fun carriesTheScheduleWithoutSerializingIt() {
        val e = estimateDeal(DealInputs(25000.0, 0.06, 60), aprAssumption)
        assertEquals(60, e.schedule.size)
        assertEquals(0.0, e.schedule.last().balance)
        assertEquals(e.totalOfPayments, e.schedule.sumOf { it.payment }, 0.01)
        assertFalse("schedule" in e.outputsToJson())
    }

    @Test fun taxAndFeeAssumptionsCarryTheReviewedOnDate() {
        val e = estimateDeal(DealInputs(25000.0, 0.06, 60, salesTaxRate = 0.07), aprAssumption)
        val dated = e.assumptions.filter { it.key == "tax.rate" || it.key == "fees.total" }
        assertEquals(2, dated.size)
        assertTrue(dated.all { it.asOf == ASSUMPTIONS_REVIEWED_ON })
    }

    @Test fun threeSingleChangeAlternatives() {
        val base = DealInputs(25000.0, 0.06, 60, downPayment = 2000.0)
        val b = estimateDeal(base, aprAssumption)
        val v = whatIfVariants(base, aprAssumption)
        assertEquals(3, v.size)
        assertEquals(mapOf<String, Any?>("termMonths" to 48), v[0].changed)
        assertEquals("48-month term", v[0].label)
        assertTrue(v[0].estimate.monthlyPayment > b.monthlyPayment)
        assertTrue(v[0].estimate.financeCharge < b.financeCharge)
        assertEquals(mapOf<String, Any?>("downPayment" to 3000.0), v[1].changed)
        assertEquals("\$1000 more down", v[1].label)
        assertTrue(v[1].estimate.monthlyPayment < b.monthlyPayment)
        assertEquals(mapOf<String, Any?>("price" to 22500.0), v[2].changed)
        assertEquals("10% lower price", v[2].label)
        assertTrue(v[2].estimate.monthlyPayment < b.monthlyPayment)
    }

    @Test fun omitsTheShorterTermBelowTwelveMonths() {
        val v = whatIfVariants(DealInputs(10000.0, 0.06, 12), aprAssumption)
        assertEquals(2, v.size)
        assertFalse(v.any { "termMonths" in it.changed })
    }
}
