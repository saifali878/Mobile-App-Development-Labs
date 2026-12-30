package pk.edu.mnsuam.kissan.data

data class RegistrationFormState(
    val fullName: String = "",
    val cnic: String = "",
    val phone: String = "",
    val district: String = "Multan",
    val landSizeAcres: String = "",
    val selectedCrops: Set<String> = emptySet(),
    val submitted: Boolean = false
) {
    val nameError: String?
        get() = if (fullName.isNotEmpty() && !Validators.validName(fullName)) "Enter at least 3 letters" else null

    val cnicError: String?
        get() = if (cnic.isNotEmpty() && !Validators.validCnic(cnic)) "CNIC must be exactly 13 digits" else null

    val phoneError: String?
        get() = if (phone.isNotEmpty() && !Validators.validPhone(phone)) "Format: 03XXXXXXXXX (11 digits)" else null

    val landSizeError: String?
        get() = if (landSizeAcres.isNotEmpty() && !Validators.validLandSize(landSizeAcres)) "Enter acres greater than 0" else null

    val isValid: Boolean
        get() = Validators.validName(fullName) &&
            Validators.validCnic(cnic) &&
            Validators.validPhone(phone) &&
            Validators.validLandSize(landSizeAcres) &&
            selectedCrops.isNotEmpty()
}

object Validators {
    private val CNIC_REGEX = Regex("^\\d{13}$")
    private val PHONE_REGEX = Regex("^03\\d{9}$")
    private val NAME_REGEX = Regex("^[\\p{L} .'-]{3,}$")

    val DISTRICTS = listOf("Multan", "Khanewal", "Lodhran", "Vehari", "Bahawalpur", "Muzaffargarh", "Shujabad")
    val CROPS = listOf("Wheat", "Cotton", "Mango", "Rice", "Sugarcane", "Maize")

    fun validName(name: String): Boolean = NAME_REGEX.matches(name.trim())

    fun validCnic(cnic: String): Boolean = CNIC_REGEX.matches(cnic.trim())

    fun validPhone(phone: String): Boolean = PHONE_REGEX.matches(phone.trim())

    fun validLandSize(raw: String): Boolean {
        val value = raw.trim().toDoubleOrNull() ?: return false
        return value > 0.0 && value <= 10_000.0
    }
}
