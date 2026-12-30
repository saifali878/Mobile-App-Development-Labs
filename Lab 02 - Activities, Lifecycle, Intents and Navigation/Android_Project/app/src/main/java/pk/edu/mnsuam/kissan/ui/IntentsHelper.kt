package pk.edu.mnsuam.kissan.ui

import android.content.Intent
import android.net.Uri

object IntentsHelper {
    const val KISSAN_HELPLINE = "080017000"

    fun dialUriString(number: String = KISSAN_HELPLINE): String =
        "tel:${number.filter { it.isDigit() || it == '+' }}"

    fun formatShareText(title: String, body: String): String =
        "$title\n\n$body\n\n— Shared via Kissan Mausam (MNSUAM)"

    fun dialHelplineIntent(number: String = KISSAN_HELPLINE): Intent =
        Intent(Intent.ACTION_DIAL, Uri.parse(dialUriString(number)))

    fun shareTipIntent(title: String, body: String): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, formatShareText(title, body))
        }
}
