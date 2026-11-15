package com.sirisdevelopment.motormind.finance

/**
 * Personal-vehicle classes in scope for the first release. Motorsport classes
 * have different financing norms and come as a separate story.
 */
enum class VehicleClass {
    /** Sedans, hatchbacks, coupes and wagons. */
    CAR,

    /** Sport-utility vehicles and crossovers. */
    SUV,

    /** Pickup trucks of any size. */
    PICKUP,

    /** Minivans and passenger vans. */
    VAN,
}
