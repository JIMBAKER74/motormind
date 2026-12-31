package com.sirisdevelopment.motormind.finance

/**
 * Trade-in equity: what the vehicle is worth minus what is owed on it.
 * Negative equity is reported plainly; it is the single most important number
 * for a buyer who still owes on their current vehicle.
 */
class TradeEquity(
    /** What the current vehicle is expected to fetch in trade, in dollars. */
    val estimatedValue: Double,
    /** Remaining loan balance on it, in dollars; zero when owned outright. */
    val payoff: Double,
    assumptions: List<Assumption>,
) : CalcResult(mapOf("estimatedValue" to estimatedValue, "payoff" to payoff), assumptions) {

    /** [estimatedValue] minus [payoff]; negative when underwater. */
    val equity: Double get() = roundCents(estimatedValue - payoff)

    /** True when more is owed than the vehicle is worth. */
    val isNegative: Boolean get() = equity < 0

    /** Negative equity as a positive amount; zero when equity is positive. */
    val shortfall: Double get() = if (isNegative) -equity else 0.0

    override fun outputsToJson(): Map<String, Any?> =
        mapOf("equity" to equity, "isNegative" to isNegative, "shortfall" to shortfall)
}

/**
 * Trade-in equity from an estimated value and a payoff, both in dollars;
 * [valueAssumption] records where the value came from. Throws [ArgumentError]
 * when either figure is negative.
 */
fun tradeEquity(estimatedValue: Double, payoff: Double, valueAssumption: Assumption): TradeEquity {
    if (estimatedValue < 0) throw ArgumentError("estimatedValue", "estimatedValue must not be negative")
    if (payoff < 0) throw ArgumentError("payoff", "payoff must not be negative")
    return TradeEquity(estimatedValue, payoff, listOf(valueAssumption))
}
