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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pk.edu.mnsuam.kissan.security.KeystoreTokenVault

data class MasvsItem(val id: String, val title: String, val status: String)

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
            MaterialTheme(colorScheme = colors) { SecurityPerfScreen() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityPerfScreen() {
    var vaultResult by remember { mutableStateOf("Tap to test Android Keystore AES-256-GCM encryption.") }
    val checklist = remember {
        listOf(
            MasvsItem("MASVS-STORAGE-1", "Sensitive auth tokens encrypted via Android Keystore (AES-GCM)", "PASS"),
            MasvsItem("MASVS-NETWORK-1", "Cleartext HTTP traffic disabled (network_security_config.xml)", "PASS"),
            MasvsItem("MASVS-CODE-2", "R8 minification & resource shrinking enabled in release build", "PASS"),
            MasvsItem("MASVS-PRIVACY-1", "Coarse location option & zero PII secrets committed to Git", "PASS"),
            MasvsItem("MASVS-RESILIENCE", "Baseline Profile & certificate pinning (recommended for prod)", "PLAN")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Security & Performance", fontWeight = FontWeight.Bold)
                        Text("Lab 11 • Keystore AES-GCM, R8 & OWASP MASVS", style = MaterialTheme.typography.labelSmall)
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
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Android Keystore Token Vault Test", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(vaultResult, style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = {
                                vaultResult = try {
                                    val cipher = KeystoreTokenVault.encrypt("demo-session-token-mnsuam")
                                    val plain = KeystoreTokenVault.decrypt(cipher)
                                    "Round-trip OK!\nEncrypted (Base64): ${cipher.take(28)}...\nDecrypted match: ${plain == "demo-session-token-mnsuam"}"
                                } catch (e: Exception) {
                                    "Keystore error: ${e.message}"
                                }
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text("Encrypt & Decrypt Demo Token") }
                    }
                }
            }
            item {
                Text("OWASP MASVS Checklist", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            items(checklist, key = { it.id }) { item ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(item.id, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(item.title, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            item.status,
                            fontWeight = FontWeight.Bold,
                            color = if (item.status == "PASS") Color(0xFF2E7D32) else Color(0xFFE65100)
                        )
                    }
                }
            }
        }
    }
}
