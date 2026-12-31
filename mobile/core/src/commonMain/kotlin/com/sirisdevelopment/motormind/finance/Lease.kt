package com.sirisdevelopment.motormind.finance

/** Money factor to APR fraction: 0.00250 is 6.0%. */
fun moneyFactorToApr(moneyFactor: Double): Double = moneyFactor * 24

/** APR fraction to money factor. */
fun aprToMoneyFactor(apr: Double): Double = apr / 24

/**
 * Largest money factor accepted: 0.05 is a 120% APR equivalent, so a larger
 * value almost always means an APR was passed where a money factor belonged.
 */
private const val MAX_PLAUSIBLE_MONEY_FACTOR = 0.05

/** Terms of a closed-end lease as an offer sheet shows them. */
data class LeaseInputs(
    /** Agreed price plus capitalized fees, before cap reduction. */
    val capitalizedCost: Double,
    /** Lessor's end-of-lease value; not negotiable. */
    val residualValue: Double,
    /** Rent-charge rate, not a percentage (0.0025 is about 6% APR). */
    val moneyFactor: Double,
    /** Lease length in months. */
    val termMonths: Int,
    /** Down payment applied to the lease. */
    val capReduction: Double = 0.0,
    /** Monthly use tax on the payment, as a fraction. */
    val salesTaxRate: Double = 0.0,
) {
    /** The inputs for the result's input record. */
    fun toJson(): Map<String, Any?> = mapOf(
        "capitalizedCost" to capitalizedCost,
        "residualValue" to residualValue,
        "moneyFactor" to moneyFactor,
        "termMonths" to termMonths,
        "capReduction" to capReduction,
        "salesTaxRate" to salesTaxRate,
    )
}

/** A lease payment in the parts an offer sheet shows. */
class LeaseEstimate(
    lease: LeaseInputs,
    /** Cap cost after the reduction. */
    val adjustedCapCost: Double,
    /** `(cap − residual) / term`. */
    val depreciationCharge: Double,
    /** `(cap + residual) × money factor`. */
    val rentCharge: Double,
    /** Depreciation plus rent, before tax. */
    val basePayment: Double,
    /** Use tax on [basePayment]. */
    val monthlyTax: Double,
    /** What is due each month. */
    val monthlyPayment: Double,
    /** [monthlyPayment] times the term. */
    val totalOfPayments: Double,
    /** The money factor as an APR fraction. */
    val aprEquivalent: Double,
    assumptions: List<Assumption>,
) : CalcResult(lease.toJson(), assumptions) {
    override fun outputsToJson(): Map<String, Any?> = mapOf(
        "adjustedCapCost" to adjustedCapCost,
        "depreciationCharge" to depreciationCharge,
        "rentCharge" to rentCharge,
        "basePayment" to basePayment,
        "monthlyTax" to monthlyTax,
        "monthlyPayment" to monthlyPayment,
        "totalOfPayments" to totalOfPayments,
        "aprEquivalent" to aprEquivalent,
    )
}

/**
 * The standard closed-end lease payment. Throws [ArgumentError] for a
 * non-positive term or a money factor outside 0–0.05.
 */
fun estimateLease(lease: LeaseInputs, moneyFactorAssumption: Assumption): LeaseEstimate {
    if (lease.termMonths <= 0) throw ArgumentError("termMonths", "termMonths must be positive")
    if (lease.moneyFactor < 0 || lease.moneyFactor > MAX_PLAUSIBLE_MONEY_FACTOR) {
        throw ArgumentError("moneyFactor", "expected a money factor like 0.0025")
    }
    val adjusted = lease.capitalizedCost - lease.capReduction
    val depreciation = roundCents((adjusted - lease.residualValue) / lease.termMonths)
    val rent = roundCents((adjusted + lease.residualValue) * lease.moneyFactor)
    val base = roundCents(depreciation + rent)
    val tax = roundCents(base * lease.salesTaxRate)
    val payment = roundCents(base + tax)
    return LeaseEstimate(
        lease = lease,
        adjustedCapCost = roundCents(adjusted),
        depreciationCharge = depreciation,
        rentCharge = rent,
        basePayment = base,
        monthlyTax = tax,
        monthlyPayment = payment,
        totalOfPayments = roundCents(payment * lease.termMonths),
        aprEquivalent = moneyFactorToApr(lease.moneyFactor),
        assumptions = listOf(
            moneyFactorAssumption,
            Assumption(
                key = "lease.residual",
                description = "Residual value set by the lessor; it is not negotiable and drives most of the payment.",
                value = fixed(lease.residualValue, 2),
                source = "user or lease offer",
                asOf = ASSUMPTIONS_REVIEWED_ON,
                illustrative = false,
            ),
        ),
    )
}
