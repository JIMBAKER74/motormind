package com.sirisdevelopment.motormind.finance

/*
 * Enum lookup by name, the way a tool argument or a stored JSON value spells
 * it: "good", " Good ", "GOOD". Every enum that crosses the model or the disk
 * boundary goes through here, so the tolerance (case, surrounding whitespace)
 * is the same everywhere.
 */

/**
 * The name an enum value has on the wire: lowercase, as the Dart app and the
 * model write it (`CreditBand.GOOD` is `"good"`).
 */
val Enum<*>.wireName: String get() = name.lowercase()

/**
 * The member of [values] whose [wireName] matches [raw], ignoring case and
 * surrounding whitespace; null for null, for an unknown name and for a value
 * that is not a name at all (a number, a map).
 */
fun <T : Enum<T>> enumByName(values: List<T>, raw: Any?): T? {
    if (raw == null) return null
    val name = raw.toString().trim().lowercase()
    return values.firstOrNull { it.wireName == name }
}

/**
 * Like [enumByName] but throws an [ArgumentError] naming [name] and listing the
 * accepted names when [raw] is null or unknown.
 */
fun <T : Enum<T>> requireEnumByName(values: List<T>, raw: Any?, name: String): T {
    val names = values.joinToString(", ") { it.wireName }
    if (raw == null) throw ArgumentError(name, "$name is required; one of $names")
    return enumByName(values, raw) ?: throw ArgumentError(name, "$name must be one of $names")
}
