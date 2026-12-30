package pk.edu.mnsuam.kissan

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Lab08RulesTest {
    @Test
    fun securityRule_allowsOwnerAndDeniesOthersAndUnauthenticated() {
        assertTrue(SecurityRuleEvaluator.canReadOrWriteUserVisit("uid-1", "uid-1"))
        assertFalse(SecurityRuleEvaluator.canReadOrWriteUserVisit("uid-1", "uid-2"))
        assertFalse(SecurityRuleEvaluator.canReadOrWriteUserVisit(null, "uid-1"))
        assertFalse(SecurityRuleEvaluator.canReadOrWriteUserVisit("", "uid-1"))
    }
}
