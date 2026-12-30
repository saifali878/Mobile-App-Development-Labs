package pk.edu.mnsuam.kissan.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pk.edu.mnsuam.kissan.data.RegistrationFormState

class RegViewModel : ViewModel() {
    private val _state = MutableStateFlow(RegistrationFormState())
    val state: StateFlow<RegistrationFormState> = _state.asStateFlow()

    fun onNameChange(value: String) {
        _state.update { it.copy(fullName = value, submitted = false) }
    }

    fun onCnicChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(13)
        _state.update { it.copy(cnic = digits, submitted = false) }
    }

    fun onPhoneChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(11)
        _state.update { it.copy(phone = digits, submitted = false) }
    }

    fun onDistrictChange(district: String) {
        _state.update { it.copy(district = district, submitted = false) }
    }

    fun onLandSizeChange(value: String) {
        val sanitized = value.filter { it.isDigit() || it == '.' }
        _state.update { it.copy(landSizeAcres = sanitized, submitted = false) }
    }

    fun onToggleCrop(crop: String) {
        _state.update { current ->
            val updated = if (crop in current.selectedCrops) {
                current.selectedCrops - crop
            } else {
                current.selectedCrops + crop
            }
            current.copy(selectedCrops = updated, submitted = false)
        }
    }

    fun submit() {
        _state.update { if (it.isValid) it.copy(submitted = true) else it }
    }

    fun reset() {
        _state.value = RegistrationFormState()
    }
}
