package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.kissan.data.KissanDbHelper
import pk.edu.mnsuam.kissan.data.VisitRepository

class Lab06SchemaTest {
    @Test
    fun dbVersion_isV2AfterMigration() {
        assertEquals(2, KissanDbHelper.DB_VERSION)
        assertEquals("kissan_field.db", KissanDbHelper.DB_NAME)
    }

    @Test
    fun visitValidation_rejectsShortNotesAndOutOfRangeScore() {
        assertTrue(VisitRepository.isValidVisitInput("Aphids on leaves", 3))
        assertFalse(VisitRepository.isValidVisitInput("hi", 3))
        assertFalse(VisitRepository.isValidVisitInput("Valid notes", -1))
        assertFalse(VisitRepository.isValidVisitInput("Valid notes", 11))
    }
}
