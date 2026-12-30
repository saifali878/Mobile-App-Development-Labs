package pk.edu.mnsuam.kissan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object ReleaseInfo {
    const val VERSION_CODE = 1
    const val VERSION_NAME = "1.0.0"
    fun isValidSemver(v: String): Boolean = Regex("^\\d+\\.\\d+\\.\\d+$").matches(v)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) {
                darkColorScheme(primary = Color(0xFF81C784), primaryContainer = Color(0xFF1B5E20))
            } else {
                lightColorScheme(primary = Color(0xFF1B5E20), primaryContainer = Color(0xFFC8E6C9))
            }
            MaterialTheme(colorScheme = colors) { ReleaseSummaryScreen() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReleaseSummaryScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kissan Release Lab", fontWeight = FontWeight.Bold)
                        Text("Lab 12 • Testing, CI & Staged Rollout", style = MaterialTheme.typography.labelSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Release Metadata", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("versionCode: ${ReleaseInfo.VERSION_CODE}")
                    Text("versionName: ${ReleaseInfo.VERSION_NAME}")
                    Text("SemVer valid: ${ReleaseInfo.isValidSemver(ReleaseInfo.VERSION_NAME)}")
                }
            }
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("CI Pipeline (.github/workflows/android.yml)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("• Checkout + JDK 17 + Gradle Cache")
                    Text("• Runs testDebugUnitTest, lintDebug, assembleDebug")
                    Text("• Uploads JUnit test report artifacts")
                }
            }
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Staged Rollout & Signing Hygiene", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("• Internal QA -> 10% Beta -> 20% -> 50% -> 100%")
                    Text("• Rollback trigger: Crash-free < 99.0% or ANR > 0.47%")
                    Text("• Upload keystore kept strictly outside Git repository")
                }
            }
        }
    }
}
