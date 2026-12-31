package com.sirisdevelopment.motormind.finance

/**
 * ISO-8601 date the bundled assumption text and the default rates in this
 * package were last reviewed. Bump it whenever a default value or a
 * description changes.
 */
const val ASSUMPTIONS_REVIEWED_ON: String = "2026-10-04"

/**
 * A stated assumption behind a computed result: what lets the UI say "this
 * number assumes X" and the model explain what would change the answer.
 */
data class Assumption(
    /** Stable machine key, e.g. `apr.used.prime`. */
    val key: String,
    /** Plain-language description shown to the person. */
    val description: String,
    /** The value used, as a string so it renders without knowing its type. */
    val value: String,
    /** Where the value came from; "user" when the person supplied it. */
    val source: String,
    /** ISO-8601 date the value was last verified. */
    val asOf: String,
    /** True when the value is a placeholder or average rather than a quote. */
    val illustrative: Boolean = true,
) {
    /** The assumption for tool results and logs, one key per field. */
    fun toJson(): Map<String, Any?> = mapOf(
        "key" to key,
        "description" to description,
        "value" to value,
        "source" to source,
        "asOf" to asOf,
        "illustrative" to illustrative,
    )
}

/**
 * Base type for every computed result. [inputs] is the exact input set, so the
 * narration guard can verify any number the model repeats; [assumptions] are
 * rendered beside the numbers.
 */
abstract class CalcResult(
    /** The exact inputs, as JSON-compatible values. */
    val inputs: Map<String, Any?>,
    /** Every assumption the computation relied on, in the order applied. */
    val assumptions: List<Assumption>,
) {
    /** Result fields only, without inputs and assumptions. */
    abstract fun outputsToJson(): Map<String, Any?>

    /** `inputs`, `outputs` and `assumptions`: what the guard and the UI read. */
    fun toJson(): Map<String, Any?> = mapOf(
        "inputs" to inputs,
        "outputs" to outputsToJson(),
        "assumptions" to assumptions.map { it.toJson() },
    )
}
