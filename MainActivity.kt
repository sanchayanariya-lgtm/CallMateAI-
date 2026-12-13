package com.callmateai

import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    var screeningRoleHeld by mutableStateOf(false)
        private set
    private val roleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        screeningRoleHeld = isScreeningEnabled()
    }
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MainScreen(this) } }
    override fun onResume() {
        super.onResume()
        screeningRoleHeld = isScreeningEnabled()
    }
    fun isScreeningEnabled(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }
    fun openAppSettings() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
    }
    fun openDefaultAppsSettings() {
        startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
    }
    fun enableScreening() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roles = getSystemService(RoleManager::class.java)
            if (roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) && !roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING))
                roleLauncher.launch(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
        }
    }
}

private data class CallItem(val caller: String, val number: String, val topic: String, val status: String)
private val sampleCalls = listOf(
    CallItem("Rahul Sharma", "+91 98XXXXXX21", "Business partnership enquiry", "AI answered"),
    CallItem("Unknown caller", "+91 70XXXXXX14", "Possible telemarketing", "Blocked"),
    CallItem("Priya Das", "+91 90XXXXXX32", "Requested a call back tomorrow", "Missed")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(activity: MainActivity) {
    val prefs = activity.getSharedPreferences("callmate", Context.MODE_PRIVATE)
    var spam by remember { mutableStateOf(prefs.getBoolean("spam", true)) }
    var busy by remember { mutableStateOf(prefs.getBoolean("busy", false)) }
    var auto by remember { mutableStateOf(prefs.getBoolean("auto", false)) }
    var assistant by remember { mutableStateOf(prefs.getString("assistant", "Maya") ?: "Maya") }
    var greeting by remember { mutableStateOf(prefs.getString("greeting", "Hello, I'm the AI assistant. How can I help?") ?: "") }
    var number by remember { mutableStateOf("") }
    var blocked by remember { mutableStateOf(prefs.getStringSet("blocked", emptySet())?.toList() ?: emptyList()) }
    var tab by remember { mutableIntStateOf(0) }
    val deviceLabel = "${Build.MANUFACTURER} ${Build.MODEL}"
    val androidLabel = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

    MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF70D6C2))) {
        Scaffold(
            topBar = { TopAppBar(title = { Column { Text("CallMate AI"); Text("Your personal AI receptionist", style = MaterialTheme.typography.labelSmall) } }) },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(tab == 0, { tab = 0 }, icon = { Text("⌂") }, label = { Text("Home") })
                    NavigationBarItem(tab == 1, { tab = 1 }, icon = { Text("◷") }, label = { Text("Calls") })
                    NavigationBarItem(tab == 2, { tab = 2 }, icon = { Text("⚙") }, label = { Text("Assistant") })
                }
            }
        ) { padding ->
            when (tab) {
                0 -> LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    item {
                        ElevatedCard {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Protection overview", style = MaterialTheme.typography.titleLarge)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Spam protection"); Switch(spam, { spam = it; prefs.edit().putBoolean("spam", it).apply() }) }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Busy mode"); Switch(busy, { busy = it; prefs.edit().putBoolean("busy", it).apply() }) }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("AI auto-answer"); Switch(auto, { auto = it; prefs.edit().putBoolean("auto", it).apply() }) }
                                Text("AI voice answering requires carrier forwarding to a connected cloud voice service.")
                            }
                        }
                    }
                    item {
                        ElevatedCard {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Realme device diagnostics", style = MaterialTheme.typography.titleLarge)
                                Text(deviceLabel)
                                Text(androidLabel)
                                Text("Build: ${Build.DISPLAY}", style = MaterialTheme.typography.bodySmall)
                                Text(if (activity.screeningRoleHeld) "Call screening role: enabled" else "Call screening role: not enabled",
                                    color = if (activity.screeningRoleHeld) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                Button(onClick = { activity.enableScreening() }, modifier = Modifier.fillMaxWidth()) {
                                    Text(if (activity.screeningRoleHeld) "Check call screening role" else "Enable Android call screening")
                                }
                                OutlinedButton(onClick = { activity.openDefaultAppsSettings() }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Open default apps settings")
                                }
                                OutlinedButton(onClick = { activity.openAppSettings() }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Open CallMate app settings")
                                }
                            }
                        }
                    }
                    item { Text("Recent activity", style = MaterialTheme.typography.titleLarge) }
                    items(sampleCalls.take(2)) { CallCard(it) }
                }
                1 -> LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { Text("Call reports", style = MaterialTheme.typography.headlineSmall) }
                    item { Text("Sample reports until call-log sync and backend are configured.") }
                    items(sampleCalls) { CallCard(it) }
                }
                else -> LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { Text("Train your assistant", style = MaterialTheme.typography.headlineSmall) }
                    item { OutlinedTextField(assistant, { assistant = it }, label = { Text("Assistant name") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(greeting, { greeting = it }, label = { Text("Opening greeting") }, minLines = 3, modifier = Modifier.fillMaxWidth()) }
                    item { Button(onClick = { prefs.edit().putString("assistant", assistant).putString("greeting", greeting).apply() }, modifier = Modifier.fillMaxWidth()) { Text("Save assistant training") } }
                    item { Divider(); Text("Blocked numbers", style = MaterialTheme.typography.titleLarge) }
                    item { OutlinedTextField(number, { number = it }, label = { Text("Phone number") }, modifier = Modifier.fillMaxWidth()) }
                    item { Button(onClick = {
                        if (number.isNotBlank()) { blocked = (blocked + number.trim()).distinct(); prefs.edit().putStringSet("blocked", blocked.toSet()).apply(); number = "" }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Add to blocklist") } }
                    items(blocked) { n ->
                        ListItem(headlineContent = { Text(n) }, trailingContent = { TextButton(onClick = { blocked = blocked - n; prefs.edit().putStringSet("blocked", blocked.toSet()).apply() }) { Text("Remove") } })
                    }
                }
            }
        }
    }
}

@Composable
private fun CallCard(item: CallItem) {
    ElevatedCard {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.caller, style = MaterialTheme.typography.titleMedium)
                Text(item.status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            Text(item.number, style = MaterialTheme.typography.bodySmall)
            Text(item.topic)
        }
    }
}
