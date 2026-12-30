package pk.edu.mnsuam.kissan

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import pk.edu.mnsuam.kissan.ui.theme.KissanTheme

class TipScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun tipScreen_displaysTitleTipAndInvokesNextCallback() {
        var clicks = 0
        rule.setContent {
            KissanTheme {
                TipScreen(
                    title = "Kissan Mausam",
                    tip = "Irrigate wheat at crown-root initiation (20–25 days after sowing).",
                    onNextTip = { clicks++ }
                )
            }
        }

        rule.onNodeWithText("Kissan Mausam").assertIsDisplayed()
        rule.onNodeWithText("Irrigate wheat at crown-root initiation (20–25 days after sowing).").assertIsDisplayed()
        rule.onNodeWithText("Next Crop Tip").performClick()
        assertEquals(1, clicks)
    }
}
