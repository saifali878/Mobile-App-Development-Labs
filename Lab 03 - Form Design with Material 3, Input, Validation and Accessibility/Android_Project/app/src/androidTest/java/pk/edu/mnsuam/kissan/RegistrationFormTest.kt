package pk.edu.mnsuam.kissan

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import pk.edu.mnsuam.kissan.ui.RegViewModel

class RegistrationFormTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun invalidCnic_disablesRegisterButton() {
        rule.setContent {
            RegistrationForm(vm = RegViewModel())
        }
        rule.onNodeWithText("CNIC (13 digits)").performTextInput("12345")
        rule.onNodeWithText("Register Farmer").assertIsNotEnabled()
    }
}
