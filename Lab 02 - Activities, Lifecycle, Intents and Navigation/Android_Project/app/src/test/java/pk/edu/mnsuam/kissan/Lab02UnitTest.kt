package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import pk.edu.mnsuam.kissan.data.CropCatalog
import pk.edu.mnsuam.kissan.data.LifecycleLogStore
import pk.edu.mnsuam.kissan.ui.IntentsHelper

class Lab02UnitTest {

    @Before
    fun setUp() {
        LifecycleLogStore.clear()
    }

    @Test
    fun cropCatalog_containsExpectedIdsAndLookupWorks() {
        assertEquals(5, CropCatalog.crops.size)
        assertNotNull(CropCatalog.findById(1))
        assertNotNull(CropCatalog.findById(3))
        assertNull(CropCatalog.findById(999))
    }

    @Test
    fun lifecycleStore_recordsInReverseChronologicalOrderAndClears() {
        LifecycleLogStore.record("onCreate", "fresh")
        LifecycleLogStore.record("onStart", "visible")
        val events = LifecycleLogStore.events.value
        assertEquals(2, events.size)
        assertEquals("onStart", events[0].callback)
        assertEquals("onCreate", events[1].callback)
        LifecycleLogStore.clear()
        assertTrue(LifecycleLogStore.events.value.isEmpty())
    }

    @Test
    fun intentsHelper_formatsDialUriAndShareText() {
        assertEquals("tel:080017000", IntentsHelper.dialUriString("0800-17000"))
        val shared = IntentsHelper.formatShareText("Wheat", "Irrigate at CRI")
        assertTrue(shared.contains("Wheat"))
        assertTrue(shared.contains("Irrigate at CRI"))
        assertTrue(shared.contains("MNSUAM"))
    }
}
