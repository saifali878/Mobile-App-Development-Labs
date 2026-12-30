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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import pk.edu.mnsuam.kissan.data.KissanDbHelper
import pk.edu.mnsuam.kissan.data.SettingsStore
import pk.edu.mnsuam.kissan.data.UserPrefs
import pk.edu.mnsuam.kissan.data.VisitRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
                FieldStorageScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldStorageScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { VisitRepository(KissanDbHelper(context.applicationContext)) }
    val settings = remember { SettingsStore(context.applicationContext) }
    val visits by repo.visits.collectAsStateWithLifecycle()
    val prefs by settings.prefs.collectAsStateWithLifecycle(initialValue = UserPrefs())
    val fmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.US) }

    var notes by remember { mutableStateOf("") }
    var selectedFieldId by remember { mutableLongStateOf(1L) }
    var pestScore by remember { mutableFloatStateOf(4f) }
    val inputValid = VisitRepository.isValidVisitInput(notes, pestScore.toInt())

    LaunchedEffect(Unit) { repo.refresh() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kissan Field Log", fontWeight = FontWeight.Bold)
                        Text("Lab 06 • SQLite v2 Schema & DataStore", style = MaterialTheme.typography.labelSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Preferred District (DataStore): ${prefs.district} | Lang: ${prefs.language}", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Multan", "Khanewal", "Vehari").forEach { d ->
                    FilterChip(
                        selected = prefs.district == d,
                        onClick = { scope.launch { settings.saveDistrict(d) } },
                        label = { Text(d) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                FilterChip(
                    selected = prefs.language == "ur",
                    onClick = { scope.launch { settings.saveLanguage(if (prefs.language == "en") "ur" else "en") } },
                    label = { Text(if (prefs.language == "ur") "UR" else "EN") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Field:", style = MaterialTheme.typography.labelLarge)
                FilterChip(
                    selected = selectedFieldId == 1L,
                    onClick = { selectedFieldId = 1L },
                    label = { Text("North Block A (#1)") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = selectedFieldId == 2L,
                    onClick = { selectedFieldId = 2L },
                    label = { Text("Canal Plot B (#2)") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }

            Text("Pest Score: ${pestScore.toInt()} / 10", style = MaterialTheme.typography.labelLarge)
            Slider(value = pestScore, onValueChange = { pestScore = it }, valueRange = 0f..10f, steps = 9)

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Field Scouting Notes (min 3 chars)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled = inputValid,
                onClick = {
                    scope.launch {
                        repo.addVisit(fieldId = selectedFieldId, pestScore = pestScore.toInt(), notes = notes.trim())
                        notes = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text("Save Visit Locally (SQLite v2)")
            }

            val unsyncedCount = visits.count { !it.synced }
            Text(
                text = "Stored Visits: ${visits.size} (Pending Local Queue: $unsyncedCount)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            LazyColumn(
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visits, key = { it.id }) { v ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Visit #${v.id} • Pest Score ${v.pestScore}/10",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = if (v.synced) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (v.synced) "Synced Flag" else "Pending",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(v.notes, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Field #${v.fieldId} • ${fmt.format(Date(v.dateMillis))} • photoUri=${v.photoUri ?: "null"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { scope.launch { repo.toggleSyncedLocalFlag(v.id, v.synced) } }) {
                                    Text(if (v.synced) "Mark Pending" else "Mark Synced Flag")
                                }
                                TextButton(onClick = { scope.launch { repo.deleteVisit(v.id) } }) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
