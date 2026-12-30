package pk.edu.mnsuam.kissan.data

import androidx.annotation.StringRes
import pk.edu.mnsuam.kissan.R

data class Crop(
    val id: Int,
    @param:StringRes val nameRes: Int,
    @param:StringRes val seasonRes: Int,
    @param:StringRes val stageRes: Int,
    @param:StringRes val advisoryRes: Int,
    @param:StringRes val districtRes: Int,
    val irrigationDays: String
)

object CropCatalog {
    val crops: List<Crop> = listOf(
        Crop(
            id = 1,
            nameRes = R.string.crop_wheat_name,
            seasonRes = R.string.season_rabi,
            stageRes = R.string.stage_wheat,
            advisoryRes = R.string.advisory_wheat,
            districtRes = R.string.district_multan,
            irrigationDays = "20–25 DAS"
        ),
        Crop(
            id = 2,
            nameRes = R.string.crop_cotton_name,
            seasonRes = R.string.season_kharif,
            stageRes = R.string.stage_cotton,
            advisoryRes = R.string.advisory_cotton,
            districtRes = R.string.district_khanewal,
            irrigationDays = "30–35 DAS"
        ),
        Crop(
            id = 3,
            nameRes = R.string.crop_mango_name,
            seasonRes = R.string.season_perennial,
            stageRes = R.string.stage_mango,
            advisoryRes = R.string.advisory_mango,
            districtRes = R.string.district_shujabad,
            irrigationDays = "10–14 days"
        ),
        Crop(
            id = 4,
            nameRes = R.string.crop_rice_name,
            seasonRes = R.string.season_kharif,
            stageRes = R.string.stage_rice,
            advisoryRes = R.string.advisory_rice,
            districtRes = R.string.district_bahawalpur,
            irrigationDays = "3–5 days"
        ),
        Crop(
            id = 5,
            nameRes = R.string.crop_sugarcane_name,
            seasonRes = R.string.season_annual,
            stageRes = R.string.stage_sugarcane,
            advisoryRes = R.string.advisory_sugarcane,
            districtRes = R.string.district_muzaffargarh,
            irrigationDays = "12–15 days"
        )
    )

    fun findById(id: Int): Crop? = crops.firstOrNull { it.id == id }
}
