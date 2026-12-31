package com.sirisdevelopment.motormind.finance

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.pow

/**
 * Standard amortized monthly payment, rounded to the cent: `P·r·(1+r)^n /
 * ((1+r)^n − 1)` with `r` the nominal [apr] over 12 and `n` the term in months.
 * [apr] is a fraction (0.065 for 6.5%); a zero APR is a straight division.
 */
fun monthlyPayment(principal: Double, apr: Double, termMonths: Int): Double {
    checkLoanArgs(principal, "principal", apr, termMonths)
    if (principal == 0.0) return 0.0
    val r = apr / 12
    if (r == 0.0) return roundCents(principal / termMonths)
    val growth = (1 + r).pow(termMonths)
    return roundCents(principal * r * growth / (growth - 1))
}

/**
 * The largest principal a [payment] can carry at [apr] over [termMonths]: the
 * inverse of [monthlyPayment], rounded down to the cent so the payment on the
 * result never exceeds [payment].
 */
fun maxPrincipal(payment: Double, apr: Double, termMonths: Int): Double {
    checkLoanArgs(payment, "payment", apr, termMonths)
    if (payment == 0.0) return 0.0
    val r = apr / 12
    if (r == 0.0) return floor(payment * termMonths * 100) / 100
    val growth = (1 + r).pow(termMonths)
    return floor(payment * (growth - 1) / (r * growth) * 100) / 100
}

/** One period of an amortization schedule; money in dollars, to the cent. */
data class AmortizationRow(
    /** One-based month number within the term. */
    val period: Int,
    /** Total paid this period; the final row absorbs rounding. */
    val payment: Double,
    /** Interest on the opening balance. */
    val interest: Double,
    /** Share of [payment] that reduces the balance. */
    val principal: Double,
    /** Balance after this payment; zero on the final row. */
    val balance: Double,
) {
    /** The row for tool results and logs. */
    fun toJson(): Map<String, Any?> = mapOf(
        "period" to period,
        "payment" to payment,
        "interest" to interest,
        "principal" to principal,
        "balance" to balance,
    )
}

/**
 * Full amortization schedule. The final row absorbs rounding so the balance
 * ends at exactly zero; when the rounded payment overshoots, the schedule
 * ends before [termMonths].
 */
fun amortizationSchedule(principal: Double, apr: Double, termMonths: Int): List<AmortizationRow> =
    amortize(principal, apr, termMonths, monthlyPayment(principal, apr, termMonths))

private fun amortize(principal: Double, apr: Double, termMonths: Int, payment: Double): List<AmortizationRow> {
    val r = apr / 12
    val rows = mutableListOf<AmortizationRow>()
    var balance = principal
    for (period in 1..termMonths) {
        val interest = roundCents(balance * r)
        var principalPart = roundCents(payment - interest)
        var thisPayment = payment
        if (period == termMonths || principalPart > balance) {
            principalPart = roundCents(balance)
            thisPayment = roundCents(principalPart + interest)
        }
        balance = roundCents(balance - principalPart)
        rows += AmortizationRow(period, thisPayment, interest, principalPart, max(0.0, balance))
        if (balance <= 0) break
    }
    return rows
}

/** Payment, total of payments and finance charge for a loan. */
class LoanSummary(
    /** Amount borrowed, in dollars. */
    val principal: Double,
    /** Nominal APR as a fraction, compounded monthly. */
    val apr: Double,
    /** Length of the loan in months. */
    val termMonths: Int,
    /** Regular monthly payment, from the amortization formula. */
    val monthlyPayment: Double,
    /** Sum of every scheduled payment, including the adjusted final one. */
    val totalOfPayments: Double,
    /** [totalOfPayments] minus [principal]. */
    val financeCharge: Double,
    /** One row per payment. */
    val schedule: List<AmortizationRow>,
    assumptions: List<Assumption>,
) : CalcResult(mapOf("principal" to principal, "apr" to apr, "termMonths" to termMonths), assumptions) {
    override fun outputsToJson(): Map<String, Any?> = mapOf(
        "monthlyPayment" to monthlyPayment,
        "totalOfPayments" to totalOfPayments,
        "financeCharge" to financeCharge,
        "scheduleLength" to schedule.size,
    )
}

/**
 * A [LoanSummary] for [principal] at [apr] over [termMonths]; the total is
 * summed from the schedule so it matches the rows to the cent.
 */
fun summarizeLoan(principal: Double, apr: Double, termMonths: Int, aprAssumption: Assumption): LoanSummary {
    val payment = monthlyPayment(principal, apr, termMonths)
    val schedule = amortize(principal, apr, termMonths, payment)
    val total = roundCents(schedule.sumOf { it.payment })
    return LoanSummary(
        principal = principal,
        apr = apr,
        termMonths = termMonths,
        monthlyPayment = payment,
        totalOfPayments = total,
        financeCharge = roundCents(total - principal),
        schedule = schedule,
        assumptions = listOf(aprAssumption),
    )
}

private fun checkLoanArgs(amount: Double, amountName: String, apr: Double, termMonths: Int) {
    if (termMonths <= 0) throw ArgumentError("termMonths", "termMonths must be positive")
    if (amount < 0) throw ArgumentError(amountName, "$amountName must not be negative")
    if (apr < 0 || apr > 1) {
        throw ArgumentError("apr", "apr must be a decimal between 0 and 1 (0.065 for 6.5%)")
    }
}
