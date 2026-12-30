package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Lab12ReleaseTest {
    @Test
    fun releaseMetadata_usesValidSemverAndPositiveCode() {
        assertTrue(ReleaseInfo.VERSION_CODE > 0)
        assertTrue(ReleaseInfo.isValidSemver(ReleaseInfo.VERSION_NAME))
        assertFalse(ReleaseInfo.isValidSemver("1.0"))
        assertEquals("1.0.0", ReleaseInfo.VERSION_NAME)
    }
}
