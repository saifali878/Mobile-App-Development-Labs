package pk.edu.mnsuam.kissan

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DetectedLabel(val text: String, val confidence: Float)

object FieldCaptureHelpers {
    fun evaluateLux(lux: Float): String = when {
        lux < 50f -> "Very Low Light — move leaf sample to shade/daylight for reliable imaging."
        lux < 500f -> "Indoor / Cloudy Light — acceptable; hold phone steady."
        lux < 15_000f -> "Good Daylight — optimal for crop-leaf scouting photos."
        else -> "Direct Harsh Sunlight — shield leaf to prevent glare and washed-out lesions."
    }

    fun formatCoordinates(lat: Double, lon: Double, coarsePrivacy: Boolean): String {
        return if (coarsePrivacy) {
            String.format(Locale.US, "%.2f, %.2f (coarse ~1.1 km privacy mode)", lat, lon)
        } else {
            String.format(Locale.US, "%.5f, %.5f (fine GPS)", lat, lon)
        }
    }

    fun formatConfidence(label: String, confidence: Float): String {
        val pct = (confidence * 100f).toInt().coerceIn(0, 100)
        return "$label — $pct%"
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
            MaterialTheme(colorScheme = colors) {
                FieldCaptureScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldCaptureScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionMessage by remember { mutableStateOf<String?>(null) }

    var lux by remember { mutableFloatStateOf(0f) }
    var lightSensorAvailable by remember { mutableStateOf(true) }

    var locationText by remember { mutableStateOf("No location requested yet.") }
    var locationBusy by remember { mutableStateOf(false) }
    var coarsePrivacy by remember { mutableStateOf(true) }
    var lastRawLocation by remember { mutableStateOf<Location?>(null) }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var capturedFilePath by remember { mutableStateOf<String?>(null) }
    var captureStatus by remember { mutableStateOf("Grant Camera permission to start live CameraX preview.") }

    var mlBusy by remember { mutableStateOf(false) }
    var mlStatus by remember { mutableStateOf("Capture a photo to run real on-device ML Kit Image Labeling.") }
    var mlLabels by remember { mutableStateOf<List<DetectedLabel>>(emptyList()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCameraPermission = results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasLocationPermission = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val denied = buildList {
            if (!hasCameraPermission) add("Camera")
            if (!hasLocationPermission) add("Location")
        }
        permissionMessage = if (denied.isEmpty()) {
            "Permissions granted. Live camera preview and GPS lookup are ready."
        } else {
            "Denied: ${denied.joinToString(", ")}. Grant them in app settings to use those hardware features."
        }
    }

    // Real Ambient Light Sensor listener (Sensor.TYPE_LIGHT)
    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (sensor == null) {
            lightSensorAvailable = false
            onDispose {}
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    lux = event?.values?.firstOrNull() ?: 0f
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    fun runMlKitOnFile(file: File) {
        mlBusy = true
        mlLabels = emptyList()
        mlStatus = "Running real ML Kit Image Labeling on ${file.name}..."
        try {
            val image = InputImage.fromFilePath(context, Uri.fromFile(file))
            val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
            labeler.process(image)
                .addOnSuccessListener { labels ->
                    mlBusy = false
                    mlLabels = labels.map { DetectedLabel(it.text, it.confidence) }
                    mlStatus = if (mlLabels.isEmpty()) {
                        "ML Kit finished with 0 labels above default confidence threshold."
                    } else {
                        "Detected ${mlLabels.size} label(s) on-device with ML Kit."
                    }
                    labeler.close()
                }
                .addOnFailureListener { e ->
                    mlBusy = false
                    mlStatus = "ML Kit inference failed: ${e.message ?: e.javaClass.simpleName}"
                    labeler.close()
                }
        } catch (e: Exception) {
            mlBusy = false
            mlStatus = "Failed to load image for ML Kit: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchRealDeviceLocation() {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
            return
        }
        locationBusy = true
        locationText = "Requesting real device/emulator location..."
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    locationBusy = false
                    lastRawLocation = loc
                    locationText = FieldCaptureHelpers.formatCoordinates(loc.latitude, loc.longitude, coarsePrivacy)
                } else {
                    // Fallback to Android LocationManager last known fix (never hard-coded!)
                    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                    val fallback = listOf(
                        LocationManager.GPS_PROVIDER,
                        LocationManager.NETWORK_PROVIDER,
                        LocationManager.PASSIVE_PROVIDER
                    ).firstNotNullOfOrNull { provider ->
                        runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
                    }
                    locationBusy = false
                    if (fallback != null) {
                        lastRawLocation = fallback
                        locationText = FieldCaptureHelpers.formatCoordinates(fallback.latitude, fallback.longitude, coarsePrivacy) +
                            " [last known ${fallback.provider}]"
                    } else {
                        locationText = "Location unavailable. On emulator: open Extended Controls → Location → Set Location. On device: enable GPS outdoors."
                    }
                }
            }
            .addOnFailureListener { e ->
                locationBusy = false
                locationText = "Location error: ${e.message ?: e.javaClass.simpleName}. Verify GPS is enabled."
            }
    }

    fun capturePhoto() {
        val capture = imageCapture
        if (!hasCameraPermission) {
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            return
        }
        if (capture == null) {
            captureStatus = "CameraX is not bound yet. Check device/emulator camera support."
            return
        }
        val dir = File(context.filesDir, "captures").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val photoFile = File(dir, "leaf_$stamp.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        captureStatus = "Capturing photo..."
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    capturedFilePath = photoFile.absolutePath
                    captureStatus = "Saved photo: ${photoFile.name} (${photoFile.length()} bytes)"
                    runMlKitOnFile(photoFile)
                }

                override fun onError(exception: ImageCaptureException) {
                    captureStatus = "Photo capture failed: ${exception.message ?: exception.imageCaptureError}"
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Field Capture & Sensors", fontWeight = FontWeight.Bold)
                        Text("Lab 10 • CameraX, GPS, Light Sensor & ML Kit", style = MaterialTheme.typography.labelSmall)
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
            // 1. Runtime Permissions
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Runtime Permissions", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "Camera: ${if (hasCameraPermission) "GRANTED" else "DENIED"}  •  Location: ${if (hasLocationPermission) "GRANTED" else "DENIED"}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (permissionMessage != null) {
                            Text(permissionMessage!!, style = MaterialTheme.typography.labelSmall)
                        }
                        if (!hasCameraPermission || !hasLocationPermission) {
                            Button(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Request Camera & Location Permissions")
                            }
                        }
                    }
                }
            }

            // 2. Real CameraX Preview & Capture
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("CameraX Live Preview & Capture", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (hasCameraPermission) {
                            AndroidView(
                                factory = { ctx ->
                                    PreviewView(ctx).apply {
                                        scaleType = PreviewView.ScaleType.FILL_CENTER
                                        val providerFuture = ProcessCameraProvider.getInstance(ctx)
                                        providerFuture.addListener({
                                            try {
                                                val provider = providerFuture.get()
                                                val preview = Preview.Builder().build().also {
                                                    it.surfaceProvider = surfaceProvider
                                                }
                                                val cap = ImageCapture.Builder()
                                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                                    .build()
                                                val selector = if (provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                                                    CameraSelector.DEFAULT_BACK_CAMERA
                                                } else if (provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                                } else {
                                                    null
                                                }
                                                if (selector == null) {
                                                    cameraError = "No camera hardware found on this device/emulator."
                                                } else {
                                                    provider.unbindAll()
                                                    provider.bindToLifecycle(lifecycleOwner, selector, preview, cap)
                                                    imageCapture = cap
                                                    cameraError = null
                                                    captureStatus = "CameraX preview active. Tap Capture Photo."
                                                }
                                            } catch (e: Exception) {
                                                cameraError = "CameraX init error: ${e.message ?: e.javaClass.simpleName}"
                                            }
                                        }, ContextCompat.getMainExecutor(ctx))
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        if (cameraError != null) {
                            Text(cameraError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(captureStatus, style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = { capturePhoto() },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Capture Photo & Run ML Kit")
                        }
                    }
                }
            }

            // 3. Captured Photo & Real ML Kit Labels
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Captured Photo & On-Device ML Kit Labels", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        val path = capturedFilePath
                        if (path != null) {
                            val bmp = remember(path) { BitmapFactory.decodeFile(path) }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Captured crop photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                        if (mlBusy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(mlStatus, style = MaterialTheme.typography.bodySmall)
                        mlLabels.forEach { item ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    FieldCaptureHelpers.formatConfidence(item.text, item.confidence),
                                    modifier = Modifier.padding(10.dp),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (path != null && !mlBusy) {
                            OutlinedButton(
                                onClick = { runMlKitOnFile(File(path)) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Re-run ML Kit Labeling")
                            }
                        }
                    }
                }
            }

            // 4. Real GPS Location (NO hard-coded coordinates)
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Real Device / Emulator GPS Location", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        if (locationBusy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(locationText, style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Coarse privacy rounding (~1.1 km)", style = MaterialTheme.typography.bodySmall)
                            Switch(
                                checked = coarsePrivacy,
                                onCheckedChange = { checked ->
                                    coarsePrivacy = checked
                                    lastRawLocation?.let { loc ->
                                        locationText = FieldCaptureHelpers.formatCoordinates(loc.latitude, loc.longitude, checked)
                                    }
                                }
                            )
                        }
                        Button(
                            onClick = { fetchRealDeviceLocation() },
                            enabled = !locationBusy,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text(if (locationBusy) "Getting GPS Fix..." else "Get Actual GPS Location")
                        }
                    }
                }
            }

            // 5. Real Ambient Light Sensor
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Live Ambient Light Sensor (TYPE_LIGHT)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (lightSensorAvailable) String.format(Locale.US, "%.1f lx", lux) else "Sensor.TYPE_LIGHT unavailable on this device",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(FieldCaptureHelpers.evaluateLux(lux), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
