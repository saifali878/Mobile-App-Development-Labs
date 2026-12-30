package pk.edu.mnsuam.kissan

import org.junit.Assert.assertEquals
import org.junit.Test

class Lab09WorkPolicyTest {
    @Test
    fun policyConstants_matchManualSpecification() {
        assertEquals(6L, WorkPolicyHelper.REPEAT_HOURS)
        assertEquals(15L, WorkPolicyHelper.BACKOFF_MINUTES)
        assertEquals("No scheduled work found.", WorkPolicyHelper.formatWorkInfos(emptyList()))
    }
}
