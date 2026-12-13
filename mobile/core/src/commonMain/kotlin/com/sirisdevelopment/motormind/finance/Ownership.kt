package com.sirisdevelopment.motormind.finance

/** How the vehicle is powered; decides how efficiency and energy price are read. */
enum class FuelType {
    /** Miles per gallon. */
    GASOLINE,

    /** Miles per gallon, fueled like [GASOLINE]. */
    HYBRID,

    /** Miles per kWh, charged at a price per kWh. */
    ELECTRIC,
}

/** Rough insurance tier, standing in for a real quote. */
enum class InsuranceBand {
    /** Cheaper than typical. */
    LOW,

    /** A national-average premium. */
    AVERAGE,

    /** Pricier than typical. */
    HIGH,
}

/** What a rough multi-year cost-of-ownership estimate needs. */
data class OwnershipInputs(
    /** Body class, which scales maintenance. */
    val vehicleClass: VehicleClass,
    /** Price paid today; the base for depreciation and sales tax. */
    val purchasePrice: Double,
    /** Expected annual mileage. */
    val milesPerYear: Int,
    /** How the vehicle is powered. */
    val fuelType: FuelType,
    /** MPG for gasoline and hybrid; miles per kWh for electric. */
    val efficiency: Double,
    /** Length of the window in years. */
    val years: Int = 5,
    /** Age at purchase. */
    val vehicleAgeYears: Int = 0,
    /** Dollars per gallon; ignored for electric. */
    val fuelPricePerGallon: Double = 3.50,
    /** Dollars per kWh; ignored for gasoline and hybrid. */
    val electricityPerKwh: Double = 0.17,
    /** Insurance tier. */
    val insuranceBand: InsuranceBand = InsuranceBand.AVERAGE,
    /** Sales tax on the purchase, counted once. */
    val salesTaxRate: Double = 0.0,
    /** Registration and plates a year. */
    val annualRegistration: Double = 150.0,
) {
    /** The inputs for the result's input record; enums by wire name. */
    fun toJson(): Map<String, Any?> = mapOf(
        "vehicleClass" to vehicleClass.wireName,
        "purchasePrice" to purchasePrice,
        "milesPerYear" to milesPerYear,
        "fuelType" to fuelType.wireName,
        "efficiency" to efficiency,
        "years" to years,
        "vehicleAgeYears" to vehicleAgeYears,
        "fuelPricePerGallon" to fuelPricePerGallon,
        "electricityPerKwh" to electricityPerKwh,
        "insuranceBand" to insuranceBand.wireName,
        "salesTaxRate" to salesTaxRate,
        "annualRegistration" to annualRegistration,
    )
}

/**
 * Rough tables behind the ownership estimate: plausible placeholders, labeled
 * illustrative in every result.
 */
object OwnershipTables {
    /** Source label on every assumption derived from these tables. */
    const val SOURCE: String = "rough national averages, placeholder until sourced tables land"

    /** ISO-8601 date last reviewed. */
    const val AS_OF: String = ASSUMPTIONS_REVIEWED_ON

    /**
     * Fraction of the original value lost by the end of each ownership year,
     * cumulative, for a vehicle bought new; every entry below 1.0.
     */
    val cumulativeDepreciation: List<Double> = listOf(0.20, 0.31, 0.40, 0.48, 0.55, 0.60, 0.65, 0.69, 0.72, 0.75)

    /** Annual maintenance and repairs by vehicle age. */
    val maintenanceByAge: List<Double> = listOf(400.0, 500.0, 650.0, 850.0, 1050.0, 1250.0, 1450.0, 1650.0, 1850.0, 2000.0)

    /** Annual premium for [band]; a `when` so a new band without one fails to compile. */
    fun annualInsuranceFor(band: InsuranceBand): Double = when (band) {
        InsuranceBand.LOW -> 1200.0
        InsuranceBand.AVERAGE -> 1900.0
        InsuranceBand.HIGH -> 2800.0
    }

    /** Scale on [maintenanceByAge] for [vehicleClass]; cars are the baseline. */
    fun maintenanceMultiplierFor(vehicleClass: VehicleClass): Double = when (vehicleClass) {
        VehicleClass.CAR -> 1.0
        VehicleClass.SUV -> 1.15
        VehicleClass.PICKUP -> 1.2
        VehicleClass.VAN -> 1.1
    }
}

/** Cost of owning the vehicle over the window, by category; dollar totals. */
class OwnershipEstimate(
    input: OwnershipInputs,
    /** Value lost over the window. */
    val depreciation: Double,
    /** Gasoline or electricity. */
    val fuelOrEnergy: Double,
    /** Insurance premiums. */
    val insurance: Double,
    /** Maintenance and repairs. */
    val maintenance: Double,
    /** Sales tax once plus registration every year. */
    val taxesAndFees: Double,
    assumptions: List<Assumption>,
) : CalcResult(input.toJson(), assumptions) {
    /** Length of the window the totals cover. */
    val years: Int = input.years

    /** Sum of every category. */
    val total: Double get() = roundCents(depreciation + fuelOrEnergy + insurance + maintenance + taxesAndFees)

    /** [total] spread over the months of the window. */
    val perMonth: Double get() = roundCents(total / (years * 12))

    override fun outputsToJson(): Map<String, Any?> = mapOf(
        "depreciation" to depreciation,
        "fuelOrEnergy" to fuelOrEnergy,
        "insurance" to insurance,
        "maintenance" to maintenance,
        "taxesAndFees" to taxesAndFees,
        "total" to total,
    )
}

/**
 * Estimates ownership cost from [OwnershipTables]. Depreciation reads the
 * curve from the vehicle's current age and scales the remaining drop to
 * today's price; windows past the tables reuse the last year. Throws
 * [ArgumentError] for a non-positive window or efficiency.
 */
fun estimateOwnership(input: OwnershipInputs): OwnershipEstimate {
    if (input.years <= 0) throw ArgumentError("years", "years must be positive")
    if (input.efficiency <= 0) throw ArgumentError("efficiency", "efficiency must be positive")

    val curve = OwnershipTables.cumulativeDepreciation
    fun lostAt(age: Int) = if (age <= 0) 0.0 else curve[index(age - 1, curve.size)]
    val startLost = lostAt(input.vehicleAgeYears)
    val endLost = lostAt(input.vehicleAgeYears + input.years)
    val depreciation = roundCents(input.purchasePrice * ((endLost - startLost) / (1 - startLost)))

    val totalMiles = input.milesPerYear * input.years
    val fuel = when (input.fuelType) {
        FuelType.ELECTRIC -> totalMiles / input.efficiency * input.electricityPerKwh
        FuelType.GASOLINE, FuelType.HYBRID -> totalMiles / input.efficiency * input.fuelPricePerGallon
    }

    val annualInsurance = OwnershipTables.annualInsuranceFor(input.insuranceBand)
    val multiplier = OwnershipTables.maintenanceMultiplierFor(input.vehicleClass)
    val byAge = OwnershipTables.maintenanceByAge
    var maintenance = 0.0
    for (y in 0 until input.years) maintenance += byAge[index(input.vehicleAgeYears + y, byAge.size)] * multiplier

    val taxes = input.purchasePrice * input.salesTaxRate + input.annualRegistration * input.years
    val electric = input.fuelType == FuelType.ELECTRIC
    return OwnershipEstimate(
        input = input,
        depreciation = depreciation,
        fuelOrEnergy = roundCents(fuel),
        insurance = roundCents(annualInsurance * input.years),
        maintenance = roundCents(maintenance),
        taxesAndFees = roundCents(taxes),
        assumptions = listOf(
            Assumption(
                key = "tco.depreciation_curve",
                description = "Class-independent depreciation curve; real curves vary widely by model and market.",
                value = "cumulative ${curve.joinToString(", ")}",
                source = OwnershipTables.SOURCE,
                asOf = OwnershipTables.AS_OF,
            ),
            Assumption(
                key = "tco.insurance",
                description = "National-average annual premium for the ${input.insuranceBand.wireName} band; your quote will differ.",
                value = fixed(annualInsurance, 0),
                source = OwnershipTables.SOURCE,
                asOf = OwnershipTables.AS_OF,
            ),
            Assumption(
                key = "tco.maintenance",
                description = "Average maintenance and repair cost by vehicle age, scaled by class.",
                value = "by age ${byAge.joinToString(", ") { fixed(it, 0) }}",
                source = OwnershipTables.SOURCE,
                asOf = OwnershipTables.AS_OF,
            ),
            Assumption(
                key = "tco.energy_price",
                description = if (electric) "Electricity price per kWh." else "Fuel price per gallon.",
                value = fixed(if (electric) input.electricityPerKwh else input.fuelPricePerGallon, 2),
                source = "user or default",
                asOf = OwnershipTables.AS_OF,
            ),
        ),
    )
}

/** A year index clamped into the tables: past the end reuses the last year. */
private fun index(i: Int, length: Int): Int = i.coerceIn(0, length - 1)
