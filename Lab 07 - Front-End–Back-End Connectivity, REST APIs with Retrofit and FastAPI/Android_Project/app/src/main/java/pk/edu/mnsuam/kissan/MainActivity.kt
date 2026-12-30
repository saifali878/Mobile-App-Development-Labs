package pk.edu.mnsuam.kissan

import android.os.Bundle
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pk.edu.mnsuam.kissan.data.Advisory
import pk.edu.mnsuam.kissan.data.AgriApiClient
import java.io.IOException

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
            MaterialTheme(colorScheme = colors) {
                OfflineFirstApiScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineFirstApiScreen() {
    val api = remember { AgriApiClient() }
    val scope = rememberCoroutineScope()
    var district by remember { mutableStateOf("Multan") }
    var advisories by remember { mutableStateOf<List<Advisory>>(AgriApiClient.offlineSeed) }
    var statusMsg by remember { mutableStateOf("Showing cached offline advisories. Tap Refresh to contact FastAPI.") }
    var isLoading by remember { mutableStateOf(false) }

    fun refresh(d: String) {
        scope.launch {
            isLoading = true
            statusMsg = "Fetching /advisories?district=$d ..."
            try {
                val live = api.fetchAdvisories(d)
                advisories = live
                statusMsg = "Online: Loaded ${live.size} advisory record(s) from FastAPI."
            } catch (e: IOException) {
                advisories = AgriApiClient.offlineSeed.filter { it.district.equals(d, true) }
                    .ifEmpty { AgriApiClient.offlineSeed }
                statusMsg = "Offline fallback (${e.javaClass.simpleName}): showing cached local advisories."
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kissan API Sync", fontWeight = FontWeight.Bold)
                        Text("Lab 07 • REST API (FastAPI) & Offline-First", style = MaterialTheme.typography.labelSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Multan", "Khanewal", "Bahawalpur").forEach { d ->
                    FilterChip(
                        selected = district == d,
                        onClick = { district = d; refresh(d) },
                        label = { Text(d) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(statusMsg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { refresh(district) },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (isLoading) "Refreshing..." else "Refresh API")
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            statusMsg = try {
                                val ok = api.uploadVisit("v-${System.currentTimeMillis()}", "North Plot", district, 5, "Demo visit upload")
                                if (ok) "POST /visits succeeded (201 Created)." else "Upload returned non-2xx status."
                            } catch (e: IOException) {
                                "Queued offline (${e.javaClass.simpleName}): server unreachable."
                            }
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Upload Visit")
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(advisories, key = { it.id }) { a ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${a.crop} — ${a.title}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(if (a.fromCache) "CACHE" else "LIVE", style = MaterialTheme.typography.labelSmall)
                            }
                            Text("${a.district} • Stage: ${a.stage}", style = MaterialTheme.typography.labelSmall)
                            Text(a.message, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
