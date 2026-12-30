package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.kissan.data.CropMediaCatalog

class Lab05CatalogTest {
    @Test
    fun catalog_hasUniqueStableKeysAndAudioAssets() {
        val items = CropMediaCatalog.items
        assertEquals(5, items.size)
        assertEquals(items.size, items.map { it.id }.toSet().size)
        assertTrue(items.all { it.audioAssetName.endsWith(".wav") })
    }
}
