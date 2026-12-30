package pk.edu.mnsuam.kissan

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import pk.edu.mnsuam.kissan.data.LifecycleLogStore
import pk.edu.mnsuam.kissan.ui.AppNav
import pk.edu.mnsuam.kissan.ui.theme.KissanTheme

class MainActivity : ComponentActivity() {

    private fun logEvent(callback: String, detail: String = "") {
        Log.d(TAG, "$callback $detail".trim())
        LifecycleLogStore.record(callback, detail)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val stateNote = if (savedInstanceState != null) "recreated (savedInstanceState != null)" else "fresh launch"
        logEvent("onCreate", stateNote)
        enableEdgeToEdge()
        setContent {
            KissanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNav()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        logEvent("onStart", "activity visible")
    }

    override fun onResume() {
        super.onResume()
        logEvent("onResume", "activity interactive")
    }

    override fun onPause() {
        logEvent("onPause", "losing focus")
        super.onPause()
    }

    override fun onStop() {
        val reason = if (isChangingConfigurations) "configuration change" else "backgrounded / covered"
        logEvent("onStop", reason)
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        logEvent("onRestart", "returning from stopped")
    }

    override fun onDestroy() {
        val reason = if (isChangingConfigurations) "configuration change (e.g., rotation)" else "finishing / killed"
        logEvent("onDestroy", reason)
        super.onDestroy()
    }

    companion object {
        const val TAG = "KissanLifecycle"
    }
}
