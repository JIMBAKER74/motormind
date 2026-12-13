package com.sirisdevelopment.motormind.finance

import kotlin.math.max
import kotlin.math.min

/**
 * Everything needed to estimate a financed purchase. Money in dollars, rates
 * as fractions; the defaults describe the simplest deal (no tax, no fees,
 * nothing down, no trade).
 */
data class DealInputs(
    /** Agreed price before tax and fees. */
    val price: Double,
    /** APR as a fraction, 0.065 for 6.5%. */
    val apr: Double,
    /** Loan length in months. */
    val termMonths: Int,
    /** Sales tax as a fraction, 0.07 for 7%. */
    val salesTaxRate: Double = 0.0,
    /** Doc, title, registration and dealer fees, summed. */
    val fees: Double = 0.0,
    /** Cash paid at signing toward the purchase. */
    val downPayment: Double = 0.0,
    /** The current vehicle's equity, or null with no trade-in. */
    val trade: TradeEquity? = null,
    /** Finance an underwater trade's shortfall (true) or pay it in cash. */
    val rollNegativeEquity: Boolean = true,
    /** Tax only the price minus the trade value, as some states do. */
    val taxCreditForTrade: Boolean = false,
) {
    /** Flat JSON; the trade reduced to its value and payoff. */
    fun toJson(): Map<String, Any?> = mapOf(
        "price" to price,
        "apr" to apr,
        "termMonths" to termMonths,
        "salesTaxRate" to salesTaxRate,
        "fees" to fees,
        "downPayment" to downPayment,
        "tradeEstimatedValue" to trade?.estimatedValue,
        "tradePayoff" to trade?.payoff,
        "rollNegativeEquity" to rollNegativeEquity,
        "taxCreditForTrade" to taxCreditForTrade,
    )
}

/**
 * A complete purchase estimate in the consumer layout: what is paid at
 * signing, what is financed, the monthly cost and the total. Dollars, to the
 * cent.
 */
class DealEstimate(
    deal: DealInputs,
    /** Sales tax on the price, or on price minus trade value with the credit. */
    val salesTax: Double,
    /** Positive equity credited toward the purchase. */
    val tradeEquityApplied: Double,
    /** Negative equity added to the loan. */
    val negativeEquityFinanced: Double,
    /** Down payment plus negative equity paid in cash; never negative. */
    val cashDueAtSigning: Double,
    /** Equity left after the whole deal is covered, owed to the buyer. */
    val cashBack: Double,
    /** The loan principal; never negative. */
    val amountFinanced: Double,
    /** Regular monthly payment on [amountFinanced]. */
    val monthlyPayment: Double,
    /** Sum of every scheduled payment. */
    val totalOfPayments: Double,
    /** [totalOfPayments] minus [amountFinanced]. */
    val financeCharge: Double,
    /** Cash at signing plus total of payments; [cashBack] not netted out. */
    val totalCost: Double,
    /** Month by month, for the payoff chart; not in [outputsToJson]. */
    val schedule: List<AmortizationRow>,
    assumptions: List<Assumption>,
) : CalcResult(deal.toJson(), assumptions) {
    override fun outputsToJson(): Map<String, Any?> = mapOf(
        "salesTax" to salesTax,
        "tradeEquityApplied" to tradeEquityApplied,
        "negativeEquityFinanced" to negativeEquityFinanced,
        "cashDueAtSigning" to cashDueAtSigning,
        "cashBack" to cashBack,
        "amountFinanced" to amountFinanced,
        "monthlyPayment" to monthlyPayment,
        "totalOfPayments" to totalOfPayments,
        "financeCharge" to financeCharge,
        "totalCost" to totalCost,
    )
}

/**
 * Estimates a financed purchase: tax on the taxable price, then fees, down
 * payment and trade equity to the amount financed, amortized over the term.
 * Surplus cash and equity come out of the down payment first, then become
 * [DealEstimate.cashBack]. Throws [ArgumentError] for a negative price or
 * down payment.
 */
fun estimateDeal(deal: DealInputs, aprAssumption: Assumption): DealEstimate {
    if (deal.price < 0) throw ArgumentError("price", "price must not be negative")
    if (deal.downPayment < 0) throw ArgumentError("downPayment", "downPayment must not be negative")
    val salesTax = salesTaxFor(deal)
    val f = financing(deal, salesTax)
    val payment = monthlyPayment(f.amountFinanced, deal.apr, deal.termMonths)
    val schedule = amortizationSchedule(f.amountFinanced, deal.apr, deal.termMonths)
    val total = roundCents(schedule.sumOf { it.payment })
    return DealEstimate(
        deal = deal,
        salesTax = salesTax,
        tradeEquityApplied = f.equityApplied,
        negativeEquityFinanced = f.negativeEquityFinanced,
        cashDueAtSigning = f.cashDueAtSigning,
        cashBack = f.cashBack,
        amountFinanced = f.amountFinanced,
        monthlyPayment = payment,
        totalOfPayments = total,
        financeCharge = roundCents(total - f.amountFinanced),
        totalCost = roundCents(f.cashDueAtSigning + total),
        schedule = schedule,
        assumptions = dealAssumptions(deal, aprAssumption),
    )
}

private fun salesTaxFor(deal: DealInputs): Double {
    val trade = deal.trade
    val taxable = if (deal.taxCreditForTrade && trade != null) max(0.0, deal.price - trade.estimatedValue) else deal.price
    return roundCents(taxable * deal.salesTaxRate)
}

private data class Financing(
    val amountFinanced: Double,
    val cashDueAtSigning: Double,
    val cashBack: Double,
    val equityApplied: Double,
    val negativeEquityFinanced: Double,
)

/**
 * Applies down payment and equity to price, tax and fees. A positive remainder
 * is financed; a negative one reduces the down payment first, and any equity
 * still left over is cash back.
 */
private fun financing(deal: DealInputs, salesTax: Double): Financing {
    val trade = deal.trade
    val positiveEquity = if (trade != null && !trade.isNegative) trade.equity else 0.0
    val shortfall = trade?.shortfall ?: 0.0
    val negativeFinanced = if (deal.rollNegativeEquity) shortfall else 0.0
    val negativeInCash = if (deal.rollNegativeEquity) 0.0 else shortfall
    val remainder = deal.price + salesTax + deal.fees - deal.downPayment - positiveEquity + negativeFinanced
    val surplus = max(0.0, -remainder)
    val uncollectedDown = min(surplus, deal.downPayment)
    val cashBack = surplus - uncollectedDown
    return Financing(
        amountFinanced = roundCents(max(0.0, remainder)),
        cashDueAtSigning = roundCents(deal.downPayment - uncollectedDown + negativeInCash),
        cashBack = roundCents(cashBack),
        equityApplied = roundCents(positiveEquity - cashBack),
        negativeEquityFinanced = roundCents(negativeFinanced),
    )
}

private fun dealAssumptions(deal: DealInputs, aprAssumption: Assumption): List<Assumption> = listOf(
    aprAssumption,
    Assumption(
        key = "tax.rate",
        description = "Sales tax rate applied to the ${if (deal.taxCreditForTrade) "price minus trade value" else "full price"}.",
        value = "${fixed(deal.salesTaxRate * 100, 2)}%",
        source = "user or state table",
        asOf = ASSUMPTIONS_REVIEWED_ON,
        illustrative = false,
    ),
    Assumption(
        key = "fees.total",
        description = "Dealer, documentation, title and registration fees as entered.",
        value = fixed(deal.fees, 2),
        source = "user",
        asOf = ASSUMPTIONS_REVIEWED_ON,
        illustrative = false,
    ),
) + (deal.trade?.assumptions ?: emptyList())
