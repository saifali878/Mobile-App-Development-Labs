package pk.edu.mnsuam.kissan

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.AssetFileDescriptor
import android.graphics.BitmapFactory
import android.location.LocationManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
import pk.edu.mnsuam.kissan.data.CropAdvisoryItem
import pk.edu.mnsuam.kissan.data.ScoutDataCatalog
import pk.edu.mnsuam.kissan.data.ScoutDbHelper
import pk.edu.mnsuam.kissan.data.ScoutRecord
import pk.edu.mnsuam.kissan.data.ScoutSettingsStore
import pk.edu.mnsuam.kissan.data.ScoutSyncClient
import pk.edu.mnsuam.kissan.data.SyncAttemptResult
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class CcpScreen(val labelEn: String, val labelUr: String, val icon: String) {
    DASHBOARD("Home", "ہوم", "🏠"),
    SCOUT("Scout", "سکاؤٹ", "🐛"),
    RECORDS("Records", "ریکارڈز", "📋"),
    ADVISORY("Advisory", "مشورے", "🌾"),
    SETTINGS("Settings", "ترتیبات", "⚙️")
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
            MaterialTheme(colorScheme = colors) {
                KissanScoutProApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KissanScoutProApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { ScoutDbHelper(context.applicationContext) }
    val settingsStore = remember { ScoutSettingsStore(context.applicationContext) }

    var settings by remember { mutableStateOf(settingsStore.load()) }
    var records by remember { mutableStateOf(db.getAllRecords()) }
    var currentScreenName by rememberSaveable { mutableStateOf(CcpScreen.DASHBOARD.name) }
    val currentScreen = CcpScreen.valueOf(currentScreenName)
    var syncBusy by remember { mutableStateOf(false) }
    var lastSyncSummary by remember { mutableStateOf("No sync attempt yet this session. Pending records stay safely in local SQLite.") }

    fun reloadRecords() {
        records = db.getAllRecords()
    }

    fun syncPendingRecords() {
        if (syncBusy) return
        val pending = db.getAllRecords().filter { !it.synced }
        if (pending.isEmpty()) {
            lastSyncSummary = "All records are already synced with the server."
            return
        }
        scope.launch {
            syncBusy = true
            var okCount = 0
            var failCount = 0
            var lastErr = ""
            for (rec in pending) {
                when (val res = ScoutSyncClient.uploadRecord(settings.serverUrl, rec)) {
                    is SyncAttemptResult.Success -> {
                        db.markSynced(rec.id)
                        okCount++
                    }
                    is SyncAttemptResult.Failure -> {
                        db.markSyncFailed(rec.id, rec.retryCount, res.reason)
                        lastErr = res.reason
                        failCount++
                    }
                }
            }
            reloadRecords()
            syncBusy = false
            lastSyncSummary = if (failCount == 0) {
                "Synced $okCount record(s) to ${settings.serverUrl}."
            } else {
                "Synced $okCount, failed $failCount (kept queued offline). Last error: $lastErr"
            }
        }
    }

    val ur = settings.urduMode

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (ur) "کسان سکاؤٹ پرو" else "Kissan Scout Pro", fontWeight = FontWeight.Bold)
                        Text(
                            if (ur) "آف لائن پیسٹ سکاؤٹنگ اور زرعی مشورے (${settings.defaultDistrict})"
                            else "CCP • Offline-First Scouting (${settings.defaultDistrict})",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val updated = settings.copy(urduMode = !settings.urduMode)
                        settings = updated
                        settingsStore.save(updated)
                    }) {
                        Text(if (ur) "EN" else "اردو")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        bottomBar = {
            NavigationBar {
                CcpScreen.entries.forEach { screen ->
                    NavigationBarItem(
                        selected = currentScreen == screen,
                        onClick = { currentScreenName = screen.name },
                        icon = { Text(screen.icon) },
                        label = { Text(if (ur) screen.labelUr else screen.labelEn) }
                    )
                }
            }
        }
    ) { padding ->
        when (currentScreen) {
            CcpScreen.DASHBOARD -> DashboardScreen(
                modifier = Modifier.padding(padding),
                records = records,
                urdu = ur,
                syncBusy = syncBusy,
                syncSummary = lastSyncSummary,
                onNavigate = { currentScreenName = it.name },
                onSyncNow = { syncPendingRecords() }
            )

            CcpScreen.SCOUT -> NewScoutScreen(
                modifier = Modifier.padding(padding),
                defaultDistrict = settings.defaultDistrict,
                urdu = ur,
                onSaveRecord = { rec ->
                    db.insertRecord(rec)
                    reloadRecords()
                    currentScreenName = CcpScreen.RECORDS.name
                }
            )

            CcpScreen.RECORDS -> SavedRecordsScreen(
                modifier = Modifier.padding(padding),
                records = records,
                urdu = ur,
                syncBusy = syncBusy,
                onDelete = { id ->
                    db.deleteRecord(id)
                    reloadRecords()
                },
                onRetrySync = { syncPendingRecords() }
            )

            CcpScreen.ADVISORY -> AdvisoryScreen(
                modifier = Modifier.padding(padding),
                urdu = ur
            )

            CcpScreen.SETTINGS -> SettingsSyncScreen(
                modifier = Modifier.padding(padding),
                settings = settings,
                syncBusy = syncBusy,
                syncSummary = lastSyncSummary,
                pendingCount = records.count { !it.synced },
                onSaveSettings = { updated ->
                    settings = updated
                    settingsStore.save(updated)
                },
                onSyncNow = { syncPendingRecords() }
            )
        }
    }
}

@Composable
private fun DashboardScreen(
    modifier: Modifier,
    records: List<ScoutRecord>,
    urdu: Boolean,
    syncBusy: Boolean,
    syncSummary: String,
    onNavigate: (CcpScreen) -> Unit,
    onSyncNow: () -> Unit
) {
    val total = records.size
    val pending = records.count { !it.synced }
    val synced = records.count { it.synced }
    val highRisk = records.count { it.pestScore >= 7 }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(Modifier.weight(1f), if (urdu) "کل ریکارڈ" else "Total Visits", "$total", MaterialTheme.colorScheme.primaryContainer)
                StatCard(Modifier.weight(1f), if (urdu) "زیر التواء سنک" else "Pending Sync", "$pending", MaterialTheme.colorScheme.secondaryContainer)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(Modifier.weight(1f), if (urdu) "سنک شدہ" else "Synced", "$synced", MaterialTheme.colorScheme.surfaceVariant)
                StatCard(Modifier.weight(1f), if (urdu) "زیادہ خطرہ (≥7)" else "High Alerts (≥7)", "$highRisk", MaterialTheme.colorScheme.errorContainer)
            }
        }
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (urdu) "فوری اقدامات" else "Quick Actions", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Button(
                        onClick = { onNavigate(CcpScreen.SCOUT) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text(if (urdu) "نئی پیسٹ سکاؤٹنگ درج کریں" else "New Pest Scouting Visit") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onNavigate(CcpScreen.RECORDS) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(if (urdu) "ریکارڈز دیکھیں" else "View Records") }
                        OutlinedButton(
                            onClick = { onNavigate(CcpScreen.ADVISORY) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) { Text(if (urdu) "فصل مشورے" else "Advisories") }
                    }
                    OutlinedButton(
                        onClick = onSyncNow,
                        enabled = !syncBusy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(if (syncBusy) "Syncing..." else if (urdu) "سرور کے ساتھ سنک کریں" else "Sync Pending Records (Real HTTP)")
                    }
                }
            }
        }
        item {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (urdu) "سنک اسٹیٹس" else "Sync Status (Honest Offline-First)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    if (syncBusy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(syncSummary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, label: String, value: String, bg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NewScoutScreen(
    modifier: Modifier,
    defaultDistrict: String,
    urdu: Boolean,
    onSaveRecord: (ScoutRecord) -> Unit
) {
    val context = LocalContext.current
    var farmerName by remember { mutableStateOf("") }
    var selectedCrop by remember { mutableStateOf("Wheat") }
    var selectedDistrict by remember { mutableStateOf(defaultDistrict) }
    var pestScore by remember { mutableFloatStateOf(3f) }
    var notes by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var pendingCameraPath by remember { mutableStateOf<String?>(null) }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved && pendingCameraPath != null) {
            photoPath = pendingCameraPath
            statusMsg = "Photo attached from camera."
        } else {
            statusMsg = "Camera capture canceled."
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            try {
                val dir = File(context.filesDir, "scout_photos").apply { mkdirs() }
                val f = File(dir, "scout_${System.currentTimeMillis()}.jpg")
                pendingCameraPath = f.absolutePath
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                takePictureLauncher.launch(uri)
            } catch (e: Exception) {
                statusMsg = "Camera launch error: ${e.message}"
            }
        } else {
            statusMsg = "Camera permission denied. Use Gallery picker or enable Camera in Settings."
        }
    }

    val pickMediaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            try {
                val dir = File(context.filesDir, "scout_photos").apply { mkdirs() }
                val dest = File(dir, "picked_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                photoPath = dest.absolutePath
                statusMsg = "Photo copied into offline app storage."
            } catch (e: Exception) {
                statusMsg = "Photo import failed: ${e.message}"
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun captureGpsFix() {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val loc = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).firstNotNullOfOrNull { p -> runCatching { lm.getLastKnownLocation(p) }.getOrNull() }
        if (loc != null) {
            latitude = loc.latitude
            longitude = loc.longitude
            statusMsg = String.format(Locale.US, "Captured GPS: %.4f, %.4f (%s)", loc.latitude, loc.longitude, loc.provider)
        } else {
            statusMsg = "No GPS fix available right now. Set location in Emulator Extended Controls or move outdoors."
        }
    }

    val locPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        val ok = res[Manifest.permission.ACCESS_FINE_LOCATION] == true || res[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (ok) captureGpsFix() else statusMsg = "Location permission denied. Record can still be saved without GPS."
    }

    val validationError = ScoutDataCatalog.validateRecord(farmerName, notes, pestScore.toInt())

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                if (urdu) "نئی فیلڈ سکاؤٹنگ وزٹ" else "New Pest Scouting Record",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        item {
            OutlinedTextField(
                value = farmerName,
                onValueChange = { farmerName = it },
                label = { Text(if (urdu) "کسان یا کھیت کا نام" else "Farmer / Plot Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Text(if (urdu) "فصل" else "Crop", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ScoutDataCatalog.crops.forEach { c ->
                    FilterChip(
                        selected = selectedCrop == c,
                        onClick = { selectedCrop = c },
                        label = { Text(c) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }
        item {
            Text(if (urdu) "ضلع" else "District", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ScoutDataCatalog.districts.take(5).forEach { d ->
                    FilterChip(
                        selected = selectedDistrict == d,
                        onClick = { selectedDistrict = d },
                        label = { Text(d) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }
        item {
            Text(if (urdu) "پیسٹ شدت: ${pestScore.toInt()} / 10" else "Pest Severity Score: ${pestScore.toInt()} / 10", fontWeight = FontWeight.SemiBold)
            Slider(
                value = pestScore,
                onValueChange = { pestScore = it },
                valueRange = 0f..10f,
                steps = 9
            )
        }
        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(if (urdu) "سکاؤٹنگ مشاہدہ" else "Scouting Observation & Notes") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            try {
                                val dir = File(context.filesDir, "scout_photos").apply { mkdirs() }
                                val f = File(dir, "scout_${System.currentTimeMillis()}.jpg")
                                pendingCameraPath = f.absolutePath
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                                takePictureLauncher.launch(uri)
                            } catch (e: Exception) {
                                statusMsg = "Camera unavailable: ${e.message}"
                            }
                        } else {
                            cameraPermLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text(if (urdu) "تصویر کھینچیں" else "Camera Photo") }
                OutlinedButton(
                    onClick = {
                        pickMediaLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text(if (urdu) "گیلری سے" else "Gallery") }
            }
        }
        item {
            if (photoPath != null) {
                val bmp = remember(photoPath) { BitmapFactory.decodeFile(photoPath) }
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Attached scouting photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(10.dp))
                    )
                }
            }
        }
        item {
            OutlinedButton(
                onClick = {
                    val hasLoc = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasLoc) captureGpsFix()
                    else locPermLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(
                    if (latitude != null && longitude != null) {
                        String.format(Locale.US, "GPS Attached: %.4f, %.4f", latitude, longitude)
                    } else if (urdu) "اصل GPS مقام حاصل کریں" else "Attach Real GPS Location"
                )
            }
        }
        if (statusMsg != null) {
            item {
                Text(statusMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
        if (validationError != null) {
            item {
                Text(validationError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        item {
            Button(
                enabled = validationError == null,
                onClick = {
                    onSaveRecord(
                        ScoutRecord(
                            farmerName = farmerName.trim(),
                            crop = selectedCrop,
                            district = selectedDistrict,
                            pestScore = pestScore.toInt(),
                            notes = notes.trim(),
                            photoPath = photoPath,
                            latitude = latitude,
                            longitude = longitude,
                            synced = false
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(if (urdu) "آف لائن محفوظ کریں (SQLite)" else "Save Record Offline (SQLite)") }
        }
    }
}

@Composable
private fun SavedRecordsScreen(
    modifier: Modifier,
    records: List<ScoutRecord>,
    urdu: Boolean,
    syncBusy: Boolean,
    onDelete: (Long) -> Unit,
    onRetrySync: () -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    val fmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.US) }
    val filtered = when (filter) {
        "Pending" -> records.filter { !it.synced }
        "Synced" -> records.filter { it.synced }
        else -> records
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Pending", "Synced").forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) }, modifier = Modifier.heightIn(min = 48.dp))
                }
            }
            OutlinedButton(onClick = onRetrySync, enabled = !syncBusy, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (syncBusy) "..." else "Retry")
            }
        }
        if (filtered.isEmpty()) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(if (urdu) "کوئی ریکارڈ موجود نہیں۔" else "No matching scouting records found.", modifier = Modifier.padding(16.dp))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { rec ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.elevatedCardElevation(2.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${rec.farmerName} • ${rec.crop}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Surface(
                                    color = if (rec.synced) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        if (rec.synced) "SYNCED" else "PENDING",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (rec.photoPath != null) {
                                val bmp = remember(rec.photoPath) { BitmapFactory.decodeFile(rec.photoPath) }
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Saved scouting photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(8.dp))
                                    )
                                }
                            }
                            Text(rec.notes, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${rec.district} • Pest ${rec.pestScore}/10 • ${fmt.format(Date(rec.createdAtMillis))}" +
                                    if (rec.latitude != null && rec.longitude != null) String.format(Locale.US, " • GPS %.4f,%.4f", rec.latitude, rec.longitude) else " • No GPS",
                                style = MaterialTheme.typography.labelSmall
                            )
                            if (!rec.synced && rec.retryCount > 0) {
                                Text(
                                    "Retries: ${rec.retryCount} • ${rec.lastSyncError ?: "Unreachable"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { onDelete(rec.id) }) { Text(if (urdu) "حذف کریں" else "Delete") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdvisoryScreen(modifier: Modifier, urdu: Boolean) {
    val context = LocalContext.current
    var playingCrop by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            player?.release()
            player = null
        }
    }

    fun playAudio(item: CropAdvisoryItem) {
        player?.release()
        player = null
        try {
            val afd: AssetFileDescriptor = context.assets.openFd(item.audioAsset)
            val mp = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener { playingCrop = null }
                prepare()
                start()
            }
            player = mp
            playingCrop = if (urdu) item.cropUr else item.cropEn
        } catch (_: Exception) {
            playingCrop = null
        }
    }

    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (playingCrop != null) {
            item {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (urdu) "چل رہا ہے: $playingCrop" else "Playing audio cue: $playingCrop")
                        TextButton(onClick = { player?.release(); player = null; playingCrop = null }) { Text("Stop") }
                    }
                }
            }
        }
        items(ScoutDataCatalog.advisories, key = { it.id }) { a ->
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (urdu) a.titleUr else a.titleEn, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("${a.district} • ${a.season}", style = MaterialTheme.typography.labelSmall)
                    Text(if (urdu) a.bodyUr else a.bodyEn, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = { playAudio(a) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(if (urdu) "آڈیو مشورہ سنیں" else "Play Audio Advisory")
                    }
                }
            }
        }
        item {
            OutlinedButton(
                onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:080017000"))) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(if (urdu) "کسان ہیلپ لائن (0800-17000)" else "Call Kissan Helpline (0800-17000)")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsSyncScreen(
    modifier: Modifier,
    settings: pk.edu.mnsuam.kissan.data.ScoutSettings,
    syncBusy: Boolean,
    syncSummary: String,
    pendingCount: Int,
    onSaveSettings: (pk.edu.mnsuam.kissan.data.ScoutSettings) -> Unit,
    onSyncNow: () -> Unit
) {
    var serverUrl by remember(settings.serverUrl) { mutableStateOf(settings.serverUrl) }
    var savedNote by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preferences (Persisted Locally)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Urdu Advisories & Labels (اردو)")
                        Switch(checked = settings.urduMode, onCheckedChange = { onSaveSettings(settings.copy(urduMode = it)) })
                    }
                    Text("Default District", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ScoutDataCatalog.districts.forEach { d ->
                            FilterChip(
                                selected = settings.defaultDistrict == d,
                                onClick = { onSaveSettings(settings.copy(defaultDistrict = d)) },
                                label = { Text(d) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Real FastAPI Synchronization", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        label = { Text("Server Base URL (e.g. http://10.0.2.2:8000)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveSettings(settings.copy(serverUrl = serverUrl.trim()))
                            savedNote = "Saved server URL."
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text("Save Server URL") }
                    if (savedNote != null) Text(savedNote!!, style = MaterialTheme.typography.labelSmall)
                    HorizontalDivider()
                    Text("Pending Offline Records: $pendingCount", fontWeight = FontWeight.SemiBold)
                    if (syncBusy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(syncSummary, style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(
                        onClick = onSyncNow,
                        enabled = !syncBusy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) { Text(if (syncBusy) "Syncing..." else "Sync Pending Records Now") }
                    Text(
                        "Honesty Policy: Records stay PENDING until the FastAPI server actually responds with HTTP 2xx.",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
