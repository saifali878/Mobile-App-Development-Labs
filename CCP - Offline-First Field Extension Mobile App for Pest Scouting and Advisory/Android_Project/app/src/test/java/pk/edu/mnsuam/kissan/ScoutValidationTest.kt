package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.kissan.data.ScoutDataCatalog
import pk.edu.mnsuam.kissan.data.ScoutRecord

class ScoutValidationTest {
    @Test
    fun validateRecord_checksNameNotesAndPestScore() {
        assertNull(ScoutDataCatalog.validateRecord("Ali Farm", "Whitefly seen on leaves", 5))
        assertNotNull(ScoutDataCatalog.validateRecord("A", "Valid notes", 5))
        assertNotNull(ScoutDataCatalog.validateRecord("Ali Farm", "no", 5))
        assertNotNull(ScoutDataCatalog.validateRecord("Ali Farm", "Valid notes", 11))
    }

    @Test
    fun catalog_hasFiveBilingualAdvisoriesWithWavAssets() {
        assertEquals(5, ScoutDataCatalog.advisories.size)
        assertTrue(ScoutDataCatalog.advisories.all { it.audioAsset.endsWith(".wav") && it.cropUr.isNotBlank() })
    }

    @Test
    fun buildVisitPayloadJson_containsCoreFields() {
        val rec = ScoutRecord(
            clientId = "cid-42",
            farmerName = "Test Plot",
            crop = "Cotton",
            district = "Multan",
            pestScore = 7,
            notes = "High whitefly count"
        )
        val json = ScoutDataCatalog.buildVisitPayloadJson(rec)
        assertTrue(json.contains("\"cid-42\""))
        assertTrue(json.contains("\"Multan\""))
        assertTrue(json.contains("\"pest_score\":7"))
    }
}
