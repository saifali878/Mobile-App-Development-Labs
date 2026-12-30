package pk.edu.mnsuam.kissan

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pk.edu.mnsuam.kissan.data.Validators
import pk.edu.mnsuam.kissan.ui.RegViewModel

class Lab03ValidationTest {

    @Test
    fun cnicValidation_accepts13DigitsOnly() {
        assertTrue(Validators.validCnic("3630212345671"))
        assertFalse(Validators.validCnic("12345"))
        assertFalse(Validators.validCnic("36302-1234567-1"))
        assertFalse(Validators.validCnic("363021234567A"))
    }

    @Test
    fun phoneValidation_acceptsPakistaniMobileFormat() {
        assertTrue(Validators.validPhone("03001234567"))
        assertFalse(Validators.validPhone("0211234567"))
        assertFalse(Validators.validPhone("0300123456"))
    }

    @Test
    fun landSizeValidation_requiresPositiveNumber() {
        assertTrue(Validators.validLandSize("12.5"))
        assertFalse(Validators.validLandSize("0"))
        assertFalse(Validators.validLandSize("-3"))
        assertFalse(Validators.validLandSize("abc"))
    }

    @Test
    fun viewModel_enablesSubmitOnlyWhenAllFieldsValid() {
        val vm = RegViewModel()
        assertFalse(vm.state.value.isValid)
        vm.onNameChange("Muhammad Ali")
        vm.onCnicChange("3630212345671")
        vm.onPhoneChange("03001234567")
        vm.onLandSizeChange("8.5")
        assertFalse(vm.state.value.isValid) // still no crop selected
        vm.onToggleCrop("Wheat")
        assertTrue(vm.state.value.isValid)
        vm.submit()
        assertTrue(vm.state.value.submitted)
    }
}
