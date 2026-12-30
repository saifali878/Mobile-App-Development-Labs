package pk.edu.mnsuam.kissan

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

const val SYNC_CHANNEL_ID = "kissan_sync_channel"
const val PERIODIC_WORK_NAME = "kissan_visit_sync"
const val ONE_TIME_WORK_TAG = "kissan_sync_once"

/**
 * Real WorkManager CoroutineWorker that executes off the main thread and posts
 * a notification (when POST_NOTIFICATIONS is granted on Android 13+).
 */
class SyncWorker(
    private val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        delay(1200) // simulate local queue scan + work off UI thread
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        postSyncNotification("Kissan Sync Worker Executed", "Background worker ran cleanly at $timestamp (no UI block).")
        return Result.success(workDataOf("completed_at" to timestamp))
    }

    private fun postSyncNotification(title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            SYNC_CHANNEL_ID,
            "Kissan Background Sync",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        nm.createNotificationChannel(channel)
        val notification = NotificationCompat.Builder(appContext, SYNC_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .build()
        nm.notify(1009, notification)
    }
}

object WorkPolicyHelper {
    const val REPEAT_HOURS = 6L
    const val BACKOFF_MINUTES = 15L

    fun formatWorkInfos(infos: List<WorkInfo>): String {
        if (infos.isEmpty()) return "No scheduled work found."
        return infos.joinToString("\n") { wi ->
            val ts = wi.outputData.getString("completed_at")
            val suffix = if (ts != null) " (done at $ts)" else ""
            "• ${wi.state.name}$suffix"
        }
    }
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
            MaterialTheme(colorScheme = colors) { BackgroundWorkScreen() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundWorkScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val wm = remember { WorkManager.getInstance(context.applicationContext) }

    val periodicInfos by wm.getWorkInfosForUniqueWorkFlow(PERIODIC_WORK_NAME)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val oneTimeInfos by wm.getWorkInfosByTagFlow(ONE_TIME_WORK_TAG)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var uiCounter by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Ready. Tap 'Run IO Sync' and tap UI Counter (+1) to verify responsiveness.") }
    var notifGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kissan Background Work", fontWeight = FontWeight.Bold)
                        Text("Lab 09 • Coroutines & Real WorkManager", style = MaterialTheme.typography.labelSmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("UI Responsiveness Probe (Dispatchers.IO)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Counter taps: $uiCounter", style = MaterialTheme.typography.headlineSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { uiCounter++ }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text("Tap UI (+1)")
                            }
                            OutlinedButton(
                                enabled = !running,
                                onClick = {
                                    scope.launch {
                                        running = true
                                        status = "Running simulated sync work on Dispatchers.IO..."
                                        val elapsed = withContext(Dispatchers.IO) {
                                            val start = System.currentTimeMillis()
                                            delay(2000)
                                            System.currentTimeMillis() - start
                                        }
                                        status = "Completed off main thread in ${elapsed} ms — UI remained responsive!"
                                        running = false
                                    }
                                },
                                modifier = Modifier.weight(1.4f).heightIn(min = 48.dp)
                            ) {
                                Text("Run IO Sync")
                            }
                        }
                        if (running) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(status, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Real WorkManager Controls", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) { Text("Grant POST_NOTIFICATIONS (Android 13+)") }
                        }
                        Button(
                            onClick = {
                                val req = OneTimeWorkRequestBuilder<SyncWorker>()
                                    .addTag(ONE_TIME_WORK_TAG)
                                    .build()
                                wm.enqueue(req)
                                status = "Enqueued real OneTimeWorkRequest (SyncWorker)."
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text("Run SyncWorker Now (One-Time)") }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    val constraints = Constraints.Builder()
                                        .setRequiredNetworkType(NetworkType.CONNECTED)
                                        .setRequiresBatteryNotLow(true)
                                        .build()
                                    val req = PeriodicWorkRequestBuilder<SyncWorker>(
                                        WorkPolicyHelper.REPEAT_HOURS,
                                        TimeUnit.HOURS
                                    )
                                        .setConstraints(constraints)
                                        .setBackoffCriteria(
                                            BackoffPolicy.EXPONENTIAL,
                                            WorkPolicyHelper.BACKOFF_MINUTES,
                                            TimeUnit.MINUTES
                                        )
                                        .build()
                                    wm.enqueueUniquePeriodicWork(
                                        PERIODIC_WORK_NAME,
                                        ExistingPeriodicWorkPolicy.KEEP,
                                        req
                                    )
                                    status = "Scheduled unique periodic work '$PERIODIC_WORK_NAME' (every 6h, CONNECTED + BatteryNotLow)."
                                },
                                modifier = Modifier.weight(1.3f).heightIn(min = 48.dp)
                            ) { Text("Schedule 6h Periodic") }
                            OutlinedButton(
                                onClick = {
                                    wm.cancelUniqueWork(PERIODIC_WORK_NAME)
                                    status = "Cancelled periodic work '$PERIODIC_WORK_NAME'."
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) { Text("Cancel") }
                        }
                        Text("One-Time Status:\n${WorkPolicyHelper.formatWorkInfos(oneTimeInfos)}", style = MaterialTheme.typography.bodySmall)
                        Text("Periodic Status ('$PERIODIC_WORK_NAME'):\n${WorkPolicyHelper.formatWorkInfos(periodicInfos)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
