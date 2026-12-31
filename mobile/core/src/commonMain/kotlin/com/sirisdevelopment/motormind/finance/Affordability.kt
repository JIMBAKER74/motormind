package com.sirisdevelopment.motormind.finance

import kotlin.math.max

/** Thresholds used to warn, never to block: rules of thumb, not lender policy. */
data class AffordabilityPolicy(
    /** Vehicle payment as a share of gross monthly income. */
    val maxPaymentToIncome: Double = 0.15,
    /** All monthly debt, including the payment, as a share of gross income. */
    val maxDebtToIncome: Double = 0.43,
    /** Longest term before a warning. */
    val maxTermMonths: Int = 72,
    /** Where the thresholds came from. */
    val source: String = "rule of thumb; not a lender guideline",
    /** ISO-8601 date last reviewed. */
    val asOf: String = ASSUMPTIONS_REVIEWED_ON,
)

/** The buyer's budget beside the payment under consideration; dollars a month. */
data class AffordabilityInputs(
    /** Gross household income a month; must be positive. */
    val monthlyGrossIncome: Double,
    /** The payment being evaluated. */
    val proposedPayment: Double,
    /** Term of the proposed loan in months. */
    val termMonths: Int,
    /** Rent or mortgage, cards, student loans, other vehicles. */
    val monthlyDebtPayments: Double = 0.0,
    /** What the person said they can pay, if they said. */
    val paymentCeiling: Double? = null,
) {
    /** The inputs for the result's input record. */
    fun toJson(): Map<String, Any?> = mapOf(
        "monthlyGrossIncome" to monthlyGrossIncome,
        "proposedPayment" to proposedPayment,
        "termMonths" to termMonths,
        "monthlyDebtPayments" to monthlyDebtPayments,
        "paymentCeiling" to paymentCeiling,
    )
}

/**
 * One guideline the payment exceeds. [code] is one of `payment_to_income`,
 * `debt_to_income`, `long_term`, `over_ceiling`.
 */
data class AffordabilityWarning(val code: String, val message: String) {
    /** The warning for tool results. */
    fun toJson(): Map<String, Any?> = mapOf("code" to code, "message" to message)
}

/** How a payment compares with the policy, plus the largest payment it allows. */
class AffordabilityResult(
    input: AffordabilityInputs,
    /** Payment over gross income, to four places. */
    val paymentToIncome: Double,
    /** All debt plus the payment over gross income, to four places. */
    val debtToIncomeAfter: Double,
    /** The lowest of the policy ceilings and the person's own. */
    val suggestedMaxPayment: Double,
    /** Every guideline exceeded, in policy order. */
    val warnings: List<AffordabilityWarning>,
    assumptions: List<Assumption>,
) : CalcResult(input.toJson(), assumptions) {
    /** True when no guideline was exceeded. */
    val withinGuidelines: Boolean get() = warnings.isEmpty()

    override fun outputsToJson(): Map<String, Any?> = mapOf(
        "paymentToIncome" to paymentToIncome,
        "debtToIncomeAfter" to debtToIncomeAfter,
        "suggestedMaxPayment" to suggestedMaxPayment,
        "withinGuidelines" to withinGuidelines,
        "warnings" to warnings.map { it.toJson() },
    )
}

/** Ratios to four places: a percentage to a hundredth of a point. */
private const val RATIO_PLACES = 4

/**
 * Compares [input] with [policy]: the ratios, the suggested maximum payment
 * (floored at zero) and one warning per guideline exceeded. Throws
 * [ArgumentError] when income is not positive.
 */
fun assessAffordability(input: AffordabilityInputs, policy: AffordabilityPolicy = AffordabilityPolicy()): AffordabilityResult {
    if (input.monthlyGrossIncome <= 0) {
        throw ArgumentError("monthlyGrossIncome", "monthlyGrossIncome must be positive")
    }
    val income = input.monthlyGrossIncome
    val pti = input.proposedPayment / income
    val dti = (input.monthlyDebtPayments + input.proposedPayment) / income
    val policyCeiling = roundCents(income * policy.maxPaymentToIncome)
    val dtiCeiling = roundCents(income * policy.maxDebtToIncome - input.monthlyDebtPayments)
    val suggested = max(0.0, listOfNotNull(policyCeiling, dtiCeiling, input.paymentCeiling).min())
    fun pct(x: Double) = fixed(x * 100, 0)
    val warnings = buildList {
        if (pti > policy.maxPaymentToIncome) {
            add(AffordabilityWarning("payment_to_income", "This payment is ${pct(pti)}% of gross monthly income; a common guideline is ${pct(policy.maxPaymentToIncome)}% or less."))
        }
        if (dti > policy.maxDebtToIncome) {
            add(AffordabilityWarning("debt_to_income", "Total monthly debt would be ${pct(dti)}% of gross income; many lenders look for ${pct(policy.maxDebtToIncome)}% or less."))
        }
        if (input.termMonths > policy.maxTermMonths) {
            add(AffordabilityWarning("long_term", "A ${input.termMonths}-month term is longer than ${policy.maxTermMonths} months; longer terms lower the payment but raise total interest and the time spent underwater."))
        }
        val ceiling = input.paymentCeiling
        if (ceiling != null && input.proposedPayment > ceiling) {
            add(AffordabilityWarning("over_ceiling", "This payment is above the ceiling you set."))
        }
    }
    return AffordabilityResult(
        input = input,
        paymentToIncome = roundTo(pti, RATIO_PLACES),
        debtToIncomeAfter = roundTo(dti, RATIO_PLACES),
        suggestedMaxPayment = suggested,
        warnings = warnings,
        assumptions = listOf(
            Assumption(
                key = "affordability.policy",
                description = "Guideline ratios: payment at most ${pct(policy.maxPaymentToIncome)}% of gross income, all debt at most ${pct(policy.maxDebtToIncome)}%, term at most ${policy.maxTermMonths} months.",
                value = "${policy.maxPaymentToIncome}/${policy.maxDebtToIncome}/${policy.maxTermMonths}",
                source = policy.source,
                asOf = policy.asOf,
            ),
        ),
    )
}
