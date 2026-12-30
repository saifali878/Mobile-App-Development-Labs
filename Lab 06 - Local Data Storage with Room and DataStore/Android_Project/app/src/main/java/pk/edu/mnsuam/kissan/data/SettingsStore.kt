package pk.edu.mnsuam.kissan.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kissanDataStore by preferencesDataStore(name = "kissan_settings")

data class UserPrefs(
    val district: String = "Multan",
    val language: String = "en"
)

class SettingsStore(private val context: Context) {
    private val keyDistrict = stringPreferencesKey("selected_district")
    private val keyLanguage = stringPreferencesKey("selected_language")

    val prefs: Flow<UserPrefs> = context.kissanDataStore.data.map { p ->
        UserPrefs(
            district = p[keyDistrict] ?: "Multan",
            language = p[keyLanguage] ?: "en"
        )
    }

    suspend fun saveDistrict(district: String) {
        context.kissanDataStore.edit { it[keyDistrict] = district }
    }

    suspend fun saveLanguage(lang: String) {
        context.kissanDataStore.edit { it[keyLanguage] = lang }
    }
}
