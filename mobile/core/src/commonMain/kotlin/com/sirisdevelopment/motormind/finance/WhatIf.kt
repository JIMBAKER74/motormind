package com.sirisdevelopment.motormind.finance

/**
 * Shortest term a what-if variant proposes: loans under a year are not a
 * product lenders offer.
 */
private const val MIN_TERM_MONTHS = 12

/** A labeled alternative to a deal, changing one input. */
class WhatIfVariant(
    /** Short name for the change, e.g. `48-month term`. */
    val label: String,
    /** The input that changed and its new value. */
    val changed: Map<String, Any?>,
    /** The full estimate with that change applied. */
    val estimate: DealEstimate,
) {
    /** The variant with its estimate nested in full. */
    fun toJson(): Map<String, Any?> = mapOf("label" to label, "changed" to changed, "estimate" to estimate.toJson())
}

/**
 * Up to three one-variable alternatives to [base]: a shorter term (omitted
 * below 12 months), more money down, a lower price. Each is a real
 * [DealEstimate].
 */
fun whatIfVariants(
    base: DealInputs,
    aprAssumption: Assumption,
    termStep: Int = 12,
    extraDown: Double = 1000.0,
    priceCut: Double = 0.10,
): List<WhatIfVariant> {
    val variants = mutableListOf<WhatIfVariant>()
    val term = base.termMonths - termStep
    if (term >= MIN_TERM_MONTHS) {
        variants += WhatIfVariant("$term-month term", mapOf("termMonths" to term), estimateDeal(base.copy(termMonths = term), aprAssumption))
    }
    val down = roundCents(base.downPayment + extraDown)
    variants += WhatIfVariant("\$${fixed(extraDown, 0)} more down", mapOf("downPayment" to down), estimateDeal(base.copy(downPayment = down), aprAssumption))
    val price = roundCents(base.price * (1 - priceCut))
    variants += WhatIfVariant("${fixed(priceCut * 100, 0)}% lower price", mapOf("price" to price), estimateDeal(base.copy(price = price), aprAssumption))
    return variants
}
