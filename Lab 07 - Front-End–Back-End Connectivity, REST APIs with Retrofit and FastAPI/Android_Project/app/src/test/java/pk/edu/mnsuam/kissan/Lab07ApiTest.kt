package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.kissan.data.AgriApiClient

class Lab07ApiTest {
    @Test
    fun offlineSeed_containsExpectedDistricts() {
        val seed = AgriApiClient.offlineSeed
        assertTrue(seed.size >= 3)
        assertTrue(seed.all { it.fromCache })
        assertEquals("Multan", seed.first().district)
    }
}
