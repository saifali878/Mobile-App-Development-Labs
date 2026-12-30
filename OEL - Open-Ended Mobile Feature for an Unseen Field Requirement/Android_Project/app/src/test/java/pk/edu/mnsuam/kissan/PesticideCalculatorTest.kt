package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import pk.edu.mnsuam.kissan.data.AreaUnit
import pk.edu.mnsuam.kissan.data.PesticideCalculator

class PesticideCalculatorTest {

    @Test
    fun sanitizeDecimal_allowsSingleDecimalAndDigitsOnly() {
        assertEquals("12.34", PesticideCalculator.sanitizeDecimal("12a.3.4b"))
        assertEquals("0.5", PesticideCalculator.sanitizeDecimal("0.5"))
        assertEquals("", PesticideCalculator.sanitizeDecimal("abc"))
    }

    @Test
    fun convertsAllFourUnitsToAcresAndBack() {
        assertEquals(2.47105, PesticideCalculator.toAcres(1.0, AreaUnit.HECTARE), 0.0001)
        assertEquals(1.0, PesticideCalculator.toAcres(8.0, AreaUnit.KANAL), 0.0001)
        assertEquals(1.0, PesticideCalculator.toAcres(160.0, AreaUnit.MARLA), 0.0001)
        assertEquals(8.0, PesticideCalculator.fromAcres(1.0, AreaUnit.KANAL), 0.0001)
        assertEquals(160.0, PesticideCalculator.fromAcres(1.0, AreaUnit.MARLA), 0.0001)
    }

    @Test
    fun calculatesCorrectTankMixForFourAcres() {
        val preset = PesticideCalculator.presets.first { it.id == "imidacloprid" }
        val result = PesticideCalculator.calculate(4.0, AreaUnit.ACRE, preset, tankCapacityLiters = 20.0)
        assertEquals(400.0, result.totalProductMl, 0.01)
        assertEquals(0.4, result.totalProductLiters, 0.001)
        assertEquals(400.0, result.totalWaterLiters, 0.01)
        assertEquals(20, result.numberOfTanks)
        assertEquals(20.0, result.mlPerTank, 0.01)
        assertEquals(32.0, result.areaInKanals, 0.01)
    }

    @Test
    fun roundsUpPartialTankCorrectly() {
        val preset = PesticideCalculator.presets.first { it.id == "emamectin" }
        // 1.1 acre * 100 L/acre = 110 L water / 20 L tank = 5.5 -> 6 tanks
        val result = PesticideCalculator.calculate(1.1, AreaUnit.ACRE, preset, tankCapacityLiters = 20.0)
        assertEquals(6, result.numberOfTanks)
        assertEquals(220.0, result.totalProductMl, 0.01)
        assertEquals(220.0 / 6.0, result.mlPerTank, 0.01)
    }

    @Test
    fun supportsCustomDoseRateOverride() {
        val preset = PesticideCalculator.presets.first { it.id == "imidacloprid" }
        val result = PesticideCalculator.calculate(2.0, AreaUnit.ACRE, preset, tankCapacityLiters = 20.0, customDoseMlPerAcre = 150.0)
        assertEquals(300.0, result.totalProductMl, 0.01)
        assertEquals(10, result.numberOfTanks)
        assertEquals(30.0, result.mlPerTank, 0.01)
    }

    @Test
    fun validatesAreaTankAndCustomDoseInputs() {
        assertNull(PesticideCalculator.validateArea("2.5", AreaUnit.ACRE))
        assertNotNull(PesticideCalculator.validateArea("", AreaUnit.ACRE))
        assertNotNull(PesticideCalculator.validateArea("0", AreaUnit.ACRE))
        assertNotNull(PesticideCalculator.validateArea("50000", AreaUnit.ACRE))
        assertNotNull(PesticideCalculator.validateArea(".", AreaUnit.ACRE))

        assertNull(PesticideCalculator.validateTankCapacity("20"))
        assertNotNull(PesticideCalculator.validateTankCapacity("0"))
        assertNotNull(PesticideCalculator.validateTankCapacity("999"))

        assertNull(PesticideCalculator.validateCustomDose(""))
        assertNull(PesticideCalculator.validateCustomDose("125"))
        assertNotNull(PesticideCalculator.validateCustomDose("0"))
        assertNotNull(PesticideCalculator.validateCustomDose("99999"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroArea() {
        PesticideCalculator.calculate(0.0, AreaUnit.ACRE, PesticideCalculator.presets.first())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOversizedTankCapacity() {
        PesticideCalculator.calculate(1.0, AreaUnit.ACRE, PesticideCalculator.presets.first(), tankCapacityLiters = 999.0)
    }
}
