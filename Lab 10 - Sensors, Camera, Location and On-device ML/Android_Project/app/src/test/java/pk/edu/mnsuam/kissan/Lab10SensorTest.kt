package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Lab10SensorTest {
    @Test
    fun lightAdvisory_classifiesAllRanges() {
        assertTrue(FieldCaptureHelpers.evaluateLux(10f).contains("Low Light"))
        assertTrue(FieldCaptureHelpers.evaluateLux(200f).contains("Indoor"))
        assertTrue(FieldCaptureHelpers.evaluateLux(5000f).contains("Good Daylight"))
        assertTrue(FieldCaptureHelpers.evaluateLux(30000f).contains("Harsh Sunlight"))
    }

    @Test
    fun formatCoordinates_appliesCoarsePrivacyRounding() {
        val coarse = FieldCaptureHelpers.formatCoordinates(30.15749, 71.52491, coarsePrivacy = true)
        val fine = FieldCaptureHelpers.formatCoordinates(30.15749, 71.52491, coarsePrivacy = false)
        assertTrue(coarse.startsWith("30.16, 71.52"))
        assertTrue(fine.startsWith("30.15749, 71.52491"))
    }

    @Test
    fun formatConfidence_clampsPercentageBounds() {
        assertEquals("Plant — 87%", FieldCaptureHelpers.formatConfidence("Plant", 0.873f))
        assertEquals("Edge — 100%", FieldCaptureHelpers.formatConfidence("Edge", 1.2f))
        assertEquals("Zero — 0%", FieldCaptureHelpers.formatConfidence("Zero", -0.1f))
    }
}
