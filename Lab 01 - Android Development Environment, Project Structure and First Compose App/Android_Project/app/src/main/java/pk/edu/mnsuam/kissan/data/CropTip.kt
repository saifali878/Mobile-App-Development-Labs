package pk.edu.mnsuam.kissan.data

import androidx.annotation.StringRes
import pk.edu.mnsuam.kissan.R

data class CropTip(
    val id: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int
)

object CropTipProvider {
    val tips: List<CropTip> = listOf(
        CropTip(
            id = 1,
            titleRes = R.string.tip_wheat_title,
            bodyRes = R.string.tip_wheat_body
        ),
        CropTip(
            id = 2,
            titleRes = R.string.tip_cotton_title,
            bodyRes = R.string.tip_cotton_body
        ),
        CropTip(
            id = 3,
            titleRes = R.string.tip_mango_title,
            bodyRes = R.string.tip_mango_body
        )
    )

    fun nextIndex(currentIndex: Int, total: Int = tips.size): Int {
        require(total > 0) { "Tip list must not be empty" }
        return (currentIndex + 1) % total
    }
}
