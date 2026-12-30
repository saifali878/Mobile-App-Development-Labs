package pk.edu.mnsuam.kissan.data

/**
 * Pure Kotlin domain logic for the OEL:
 * Offline Pesticide-Dose Calculator with Unit Conversion (Acre <-> Hectare <-> Kanal <-> Marla, mL <-> L).
 * Constraints: offline-first, Android 10+ (2 GB RAM), zero external libraries (< 5 MB APK growth).
 */
enum class AreaUnit(val label: String, val acresPerUnit: Double) {
    ACRE("Acre", 1.0),
    HECTARE("Hectare", 2.47105),
    KANAL("Kanal", 0.125),
    MARLA("Marla", 0.00625)
}

data class PesticidePreset(
    val id: String,
    val name: String,
    val targetPest: String,
    val crop: String,
    val doseMlPerAcre: Double,
    val sprayVolumeLitersPerAcre: Double,
    val preHarvestIntervalDays: Int
)

data class DoseCalculationResult(
    val areaInAcres: Double,
    val areaInHectares: Double,
    val areaInKanals: Double,
    val areaInMarlas: Double,
    val totalProductMl: Double,
    val totalProductLiters: Double,
    val totalWaterLiters: Double,
    val numberOfTanks: Int,
    val tankCapacityLiters: Double,
    val mlPerTank: Double
)

object PesticideCalculator {
    const val MAX_AREA_ACRES = 10_000.0
    const val MAX_TANK_LITERS = 500.0
    const val MAX_DOSE_ML_PER_ACRE = 10_000.0

    val presets: List<PesticidePreset> = listOf(
        PesticidePreset("imidacloprid", "Imidacloprid 20% SL", "Whitefly / Aphid", "Cotton / Wheat", 100.0, 100.0, 21),
        PesticidePreset("emamectin", "Emamectin Benzoate 1.9% EC", "Bollworm / Armyworm", "Cotton / Maize", 200.0, 100.0, 14),
        PesticidePreset("lambda", "Lambda-Cyhalothrin 2.5% EC", "Mango Hopper / Thrips", "Mango / Cotton", 250.0, 120.0, 14),
        PesticidePreset("azoxystrobin", "Azoxystrobin 23% SC", "Yellow Rust / Powdery Mildew", "Wheat / Mango", 120.0, 100.0, 28)
    )

    fun sanitizeDecimal(input: String): String {
        val sb = StringBuilder()
        var dotSeen = false
        for (c in input) {
            if (c.isDigit()) {
                sb.append(c)
            } else if (c == '.' && !dotSeen) {
                sb.append(c)
                dotSeen = true
            }
        }
        return sb.toString()
    }

    fun validateArea(raw: String, unit: AreaUnit): String? {
        if (raw.isBlank()) return "Enter field area."
        val value = raw.toDoubleOrNull() ?: return "Enter a valid decimal number."
        if (value <= 0.0) return "Area must be greater than 0."
        val acres = value * unit.acresPerUnit
        if (acres > MAX_AREA_ACRES) return "Area exceeds maximum limit (${MAX_AREA_ACRES.toInt()} acres)."
        return null
    }

    fun validateTankCapacity(raw: String): String? {
        if (raw.isBlank()) return "Enter tank capacity (L)."
        val value = raw.toDoubleOrNull() ?: return "Enter a valid decimal number."
        if (value <= 0.0) return "Tank capacity must be greater than 0 L."
        if (value > MAX_TANK_LITERS) return "Tank capacity cannot exceed ${MAX_TANK_LITERS.toInt()} L."
        return null
    }

    fun validateCustomDose(raw: String): String? {
        if (raw.isBlank()) return null // optional override
        val value = raw.toDoubleOrNull() ?: return "Enter a valid decimal dose."
        if (value <= 0.0) return "Dose rate must be greater than 0 mL/acre."
        if (value > MAX_DOSE_ML_PER_ACRE) return "Dose rate looks too high (max ${MAX_DOSE_ML_PER_ACRE.toInt()} mL/acre)."
        return null
    }

    fun toAcres(area: Double, unit: AreaUnit): Double {
        require(area > 0.0 && area.isFinite()) { "Area must be positive and finite" }
        return area * unit.acresPerUnit
    }

    fun fromAcres(acres: Double, target: AreaUnit): Double {
        require(acres >= 0.0 && acres.isFinite()) { "Acres must be non-negative and finite" }
        return acres / target.acresPerUnit
    }

    fun calculate(
        area: Double,
        unit: AreaUnit,
        preset: PesticidePreset,
        tankCapacityLiters: Double = 20.0,
        customDoseMlPerAcre: Double? = null
    ): DoseCalculationResult {
        require(tankCapacityLiters > 0.0 && tankCapacityLiters <= MAX_TANK_LITERS) { "Invalid tank capacity" }
        val doseRate = customDoseMlPerAcre ?: preset.doseMlPerAcre
        require(doseRate > 0.0 && doseRate <= MAX_DOSE_ML_PER_ACRE) { "Invalid dose rate" }

        val acres = toAcres(area, unit)
        require(acres <= MAX_AREA_ACRES) { "Area exceeds limit" }

        val totalMl = acres * doseRate
        val totalWater = acres * preset.sprayVolumeLitersPerAcre
        val tanks = kotlin.math.ceil(totalWater / tankCapacityLiters).toInt().coerceAtLeast(1)
        val mlPerTank = totalMl / tanks

        return DoseCalculationResult(
            areaInAcres = acres,
            areaInHectares = fromAcres(acres, AreaUnit.HECTARE),
            areaInKanals = fromAcres(acres, AreaUnit.KANAL),
            areaInMarlas = fromAcres(acres, AreaUnit.MARLA),
            totalProductMl = totalMl,
            totalProductLiters = totalMl / 1000.0,
            totalWaterLiters = totalWater,
            numberOfTanks = tanks,
            tankCapacityLiters = tankCapacityLiters,
            mlPerTank = mlPerTank
        )
    }
}
