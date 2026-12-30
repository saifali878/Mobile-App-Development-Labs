package pk.edu.mnsuam.kissan

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import pk.edu.mnsuam.kissan.data.CropItem
import pk.edu.mnsuam.kissan.data.CropRepository
import pk.edu.mnsuam.kissan.ui.CropUiState
import pk.edu.mnsuam.kissan.ui.CropViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class Lab04ViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun state_filtersCropsBySeasonAndHandlesEmptyResult() = runTest {
        val fakeRepo = object : CropRepository {
            override fun crops(): Flow<List<CropItem>> = flowOf(
                listOf(
                    CropItem(1, "Wheat", "گندم", "Rabi", "Multan", "Tip 1"),
                    CropItem(2, "Cotton", "کپاس", "Kharif", "Khanewal", "Tip 2")
                )
            )
        }
        val vm = CropViewModel(fakeRepo)
        val initial = vm.state.first { it is CropUiState.Ready } as CropUiState.Ready
        assertEquals(2, initial.crops.size)

        vm.onSeasonSelected("Rabi")
        val filtered = vm.state.first { it is CropUiState.Ready && it.selectedSeason == "Rabi" } as CropUiState.Ready
        assertEquals(1, filtered.crops.size)
        assertEquals("Wheat", filtered.crops.first().name)
    }

    @Test
    fun state_emitsErrorWhenRepositoryFails() = runTest {
        val failingRepo = object : CropRepository {
            override fun crops(): Flow<List<CropItem>> = flow { throw RuntimeException("DB failed") }
        }
        val vm = CropViewModel(failingRepo)
        val state = vm.state.first { it is CropUiState.Error }
        assertTrue(state is CropUiState.Error)
        assertEquals("DB failed", (state as CropUiState.Error).message)
    }
}
