package pk.edu.mnsuam.kissan.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class CropItem(
    val id: Int,
    val name: String,
    val urduName: String,
    val season: String,
    val district: String,
    val advisory: String
)

interface CropDataSource {
    suspend fun fetchCrops(): List<CropItem>
}

class LocalCropDataSource : CropDataSource {
    override suspend fun fetchCrops(): List<CropItem> {
        delay(200) // simulate local I/O read
        return listOf(
            CropItem(1, "Wheat (Gandum)", "گندم", "Rabi", "Multan", "Irrigate at crown-root initiation (20–25 DAS)."),
            CropItem(2, "Cotton (Kapas)", "کپاس", "Kharif", "Khanewal", "Scout 20 plants/acre early morning for whitefly."),
            CropItem(3, "Mango (Aam)", "آم", "Perennial", "Shujabad", "Clear fallen fruit weekly to reduce fruit fly."),
            CropItem(4, "Rice (Chawal)", "چاول", "Kharif", "Bahawalpur", "Maintain 2–3 inch standing water during tillering."),
            CropItem(5, "Sugarcane (Ganna)", "گنا", "Annual", "Muzaffargarh", "Earth up stalks to prevent monsoon lodging.")
        )
    }
}

interface CropRepository {
    fun crops(): Flow<List<CropItem>>
}

class DefaultCropRepository(
    private val dataSource: CropDataSource
) : CropRepository {
    override fun crops(): Flow<List<CropItem>> = flow {
        emit(dataSource.fetchCrops())
    }
}
