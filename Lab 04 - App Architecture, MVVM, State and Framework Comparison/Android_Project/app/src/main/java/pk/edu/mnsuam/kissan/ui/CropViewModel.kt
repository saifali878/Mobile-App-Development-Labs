package pk.edu.mnsuam.kissan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import pk.edu.mnsuam.kissan.data.CropItem
import pk.edu.mnsuam.kissan.data.CropRepository
import pk.edu.mnsuam.kissan.data.DefaultCropRepository
import pk.edu.mnsuam.kissan.data.LocalCropDataSource

sealed interface CropUiState {
    data object Loading : CropUiState
    data class Ready(val crops: List<CropItem>, val selectedSeason: String) : CropUiState
    data class Error(val message: String) : CropUiState
}

/**
 * Simple manual dependency-injection container mirroring a Hilt @Module/@Singleton graph
 * so the project remains lightweight and builds cleanly even without annotation-processing overhead.
 * See di/HiltModuleReference.kt.txt for the equivalent @HiltViewModel / @Module annotations.
 */
object AppContainer {
    val cropRepository: CropRepository by lazy {
        DefaultCropRepository(LocalCropDataSource())
    }
}

class CropViewModel(
    private val repository: CropRepository
) : ViewModel() {

    private val seasonFilter = MutableStateFlow("All")

    val state: StateFlow<CropUiState> = combine(
        repository.crops()
            .map<List<CropItem>, Result<List<CropItem>>> { Result.success(it) }
            .catch { emit(Result.failure(it)) },
        seasonFilter
    ) { result, season ->
        result.fold(
            onSuccess = { list ->
                val filtered = if (season == "All") list else list.filter { it.season.equals(season, ignoreCase = true) }
                CropUiState.Ready(crops = filtered, selectedSeason = season)
            },
            onFailure = { err ->
                CropUiState.Error(err.message ?: "Unexpected repository error")
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CropUiState.Loading
    )

    fun onSeasonSelected(season: String) {
        seasonFilter.value = season
    }

    class Factory(
        private val repo: CropRepository = AppContainer.cropRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CropViewModel(repo) as T
        }
    }
}
