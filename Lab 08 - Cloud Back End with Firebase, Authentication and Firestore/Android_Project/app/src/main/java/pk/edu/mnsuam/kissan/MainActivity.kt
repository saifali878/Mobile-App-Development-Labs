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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/**
 * Lab 08 Cloud Backend Demo (Firebase Auth / Firestore / FCM Ready).
 * Note: Per academic integrity & secret hygiene, no real google-services.json API keys are
 * committed. The app demonstrates the exact Auth + user-scoped Firestore path
 * (users/{uid}/visits) and district topic subscription (alerts_multan) with a local
 * security-rule evaluator matching Firebase_Config/firestore.rules.
 */
data class CloudVisit(val id: String, val ownerUid: String, val crop: String, val note: String, val topic: String)

object SecurityRuleEvaluator {
    fun canReadOrWriteUserVisit(authUid: String?, documentOwnerUid: String): Boolean =
        authUid != null && authUid.isNotBlank() && authUid == documentOwnerUid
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
            MaterialTheme(colorScheme = colors) { FirebaseDemoScreen() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirebaseDemoScreen() {
    var email by remember { mutableStateOf("field.officer@mnsuam.edu.pk") }
    var password by remember { mutableStateOf("demo1234") }
    var signedInUid by remember { mutableStateOf<String?>(null) }
    var subscribedTopic by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Not signed in (local Firebase Rules simulation mode — add google-services.json for live cloud).") }
    val visits = remember {
        mutableStateListOf(
            CloudVisit("v1", "uid-mnsuam-01", "Wheat", "CRI irrigation reminder logged", "alerts_multan"),
            CloudVisit("v2", "uid-other-99", "Cotton", "Private visit of another officer", "alerts_khanewal")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kissan Cloud Sync", fontWeight = FontWeight.Bold)
                        Text("Lab 08 • Firebase Auth, Firestore Rules & FCM", style = MaterialTheme.typography.labelSmall)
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
            if (signedInUid == null) {
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        signedInUid = "uid-mnsuam-01"
                        status = "Signed in as $email (UID: uid-mnsuam-01). Rules now allow reading users/uid-mnsuam-01/visits only."
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Sign In (Auth Demo)") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            visits.add(0, CloudVisit("v${visits.size + 1}", signedInUid!!, "Mango", "Hopper scouting check", "alerts_multan"))
                            status = "Saved to users/$signedInUid/visits."
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Add Visit") }
                    OutlinedButton(
                        onClick = {
                            subscribedTopic = !subscribedTopic
                            status = if (subscribedTopic) "Subscribed to FCM topic: alerts_multan" else "Unsubscribed from alerts_multan"
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text(if (subscribedTopic) "Topic ON" else "Subscribe FCM") }
                }
                OutlinedButton(
                    onClick = { signedInUid = null; status = "Signed out." },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Sign Out") }
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(status, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
            }

            Text("Firestore Security Rule Evaluation (users/{uid}/visits)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            LazyColumn(contentPadding = PaddingValues(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visits, key = { it.id }) { v ->
                    val allowed = SecurityRuleEvaluator.canReadOrWriteUserVisit(signedInUid, v.ownerUid)
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${v.crop} (${v.id})", fontWeight = FontWeight.Bold)
                                Text(
                                    if (allowed) "ALLOW" else "DENY",
                                    color = if (allowed) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("Owner: ${v.ownerUid} • Topic: ${v.topic}", style = MaterialTheme.typography.labelSmall)
                            Text(if (allowed) v.note else "[Hidden by security rule: auth.uid != uid]", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
