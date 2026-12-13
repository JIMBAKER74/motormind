package com.sirisdevelopment.motormind.finance

/**
 * A calculator argument out of range. [argName] names the argument, so a tool
 * handler can turn the error into the correction the model is shown; the
 * Dart package's `ArgumentError.value(value, name, message)`.
 */
class ArgumentError(val argName: String?, message: String) : IllegalArgumentException(message)

/** Data read from a file or the model that does not have the expected shape. */
class FormatError(message: String) : IllegalArgumentException(message)
