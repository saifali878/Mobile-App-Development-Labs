package pk.edu.mnsuam.kissan.data

import androidx.annotation.StringRes
import pk.edu.mnsuam.kissan.R

data class CropMediaItem(
    val id: Int,
    @param:StringRes val nameRes: Int,
    @param:StringRes val summaryRes: Int,
    @param:StringRes val seasonRes: Int,
    val colorHex: Long,
    val audioAssetName: String
)

object CropMediaCatalog {
    val items = listOf(
        CropMediaItem(1, R.string.crop_wheat, R.string.summary_wheat, R.string.season_rabi, 0xFFFBC02D, "advisory_wheat_ur.wav"),
        CropMediaItem(2, R.string.crop_cotton, R.string.summary_cotton, R.string.season_kharif, 0xFF66BB6A, "advisory_cotton_ur.wav"),
        CropMediaItem(3, R.string.crop_mango, R.string.summary_mango, R.string.season_perennial, 0xFFFF8F00, "advisory_mango_ur.wav"),
        CropMediaItem(4, R.string.crop_rice, R.string.summary_rice, R.string.season_kharif, 0xFF29B6F6, "advisory_rice_ur.wav"),
        CropMediaItem(5, R.string.crop_sugarcane, R.string.summary_sugarcane, R.string.season_annual, 0xFF8D6E63, "advisory_sugarcane_ur.wav")
    )
}
