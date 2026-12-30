package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.kissan.data.CropTipProvider

class CropTipTest {

    @Test
    fun tipList_containsThreeUniqueTips() {
        val tips = CropTipProvider.tips
        assertEquals(3, tips.size)
        assertEquals(3, tips.map { it.id }.toSet().size)
    }

    @Test
    fun nextIndex_wrapsAroundToZero() {
        assertEquals(1, CropTipProvider.nextIndex(0, 3))
        assertEquals(2, CropTipProvider.nextIndex(1, 3))
        assertEquals(0, CropTipProvider.nextIndex(2, 3))
    }

    @Test(expected = IllegalArgumentException::class)
    fun nextIndex_rejectsEmptyList() {
        CropTipProvider.nextIndex(0, 0)
    }

    @Test
    fun firstTip_usesExpectedId() {
        assertTrue(CropTipProvider.tips.first().id == 1)
    }
}
