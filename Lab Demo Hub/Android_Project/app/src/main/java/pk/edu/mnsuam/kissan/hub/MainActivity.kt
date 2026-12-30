package pk.edu.mnsuam.kissan.hub

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class LabEntry(val tag: String, val title: String, val subtitle: String, val packageName: String, val priority: Boolean = false)

private val labs = listOf(
    LabEntry("CCP", "Kissan Scout Pro", "5-tab SQLite, Camera, GPS, Audio & Real Sync", "pk.edu.mnsuam.kissan.ccp", priority = true),
    LabEntry("Lab 10", "CameraX, GPS, Sensor & ML Kit", "Live preview, capture, ML labels & light sensor", "pk.edu.mnsuam.kissan.lab10", priority = true),
    LabEntry("OEL", "Offline Pesticide-Dose Calc", "4-unit conversion, custom rate & validation", "pk.edu.mnsuam.kissan.oel", priority = true),
    LabEntry("Lab 01", "First Compose App", "Kissan Mausam tips, Light/Dark & Urdu RTL", "pk.edu.mnsuam.kissan"),
    LabEntry("Lab 02", "Lifecycle, Intents & Navigation", "Live callback log, Dial/Share & NavHost", "pk.edu.mnsuam.kissan.lab02"),
    LabEntry("Lab 03", "Material 3 Form & A11y", "CNIC/phone validation, chips & 48dp targets", "pk.edu.mnsuam.kissan.lab03"),
    LabEntry("Lab 04", "MVVM & StateFlow", "Layered Repository + season filtering", "pk.edu.mnsuam.kissan.lab04"),
    LabEntry("Lab 05", "Lists, Media & Urdu RTL", "LazyColumn + local WAV advisory player", "pk.edu.mnsuam.kissan.lab05"),
    LabEntry("Lab 06", "SQLite v2 & DataStore", "Farmer/Field/Visit schema + prefs", "pk.edu.mnsuam.kissan.lab06"),
    LabEntry("Lab 07", "REST API & Offline-First", "FastAPI client + cache fallback", "pk.edu.mnsuam.kissan.lab07"),
    LabEntry("Lab 08", "Firebase Rules Demo", "Auth gating + users/{uid}/visits rules", "pk.edu.mnsuam.kissan.lab08"),
    LabEntry("Lab 09", "Coroutines & WorkManager", "IO probe + real SyncWorker & notification", "pk.edu.mnsuam.kissan.lab09"),
    LabEntry("Lab 11", "Security & MASVS", "Keystore AES-GCM vault + R8 (1.54 MB)", "pk.edu.mnsuam.kissan.lab11"),
    LabEntry("Lab 12", "Release & CI Plan", "Version metadata, CI & rollout checklist", "pk.edu.mnsuam.kissan.lab12")
)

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
            MaterialTheme(colorScheme = colors) { DemoHubScreen() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoHubScreen() {
    val context = LocalContext.current
    val pm = context.packageManager

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("IT-603 Lab Demo Hub", fontWeight = FontWeight.Bold)
                        Text("MNSUAM • Launches Standalone Lab APKs", style = MaterialTheme.typography.labelSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(labs, key = { it.packageName }) { entry ->
                val launchIntent: Intent? = pm.getLaunchIntentForPackage(entry.packageName)
                val installed = launchIntent != null
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = if (entry.priority) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        entry.tag,
                                        color = if (entry.priority) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(entry.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            }
                            Text(entry.subtitle, style = MaterialTheme.typography.bodySmall)
                            Text(
                                if (installed) "Installed • ${entry.packageName}" else "Not installed yet • ${entry.packageName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (installed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = {
                                if (launchIntent != null) {
                                    context.startActivity(launchIntent)
                                } else {
                                    Toast.makeText(context, "Install ${entry.tag} APK first.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = installed,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Open")
                        }
                    }
                }
            }
        }
    }
}
