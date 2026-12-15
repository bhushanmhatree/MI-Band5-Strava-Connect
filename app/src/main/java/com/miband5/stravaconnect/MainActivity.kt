package com.miband5.stravaconnect

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val logs = mutableStateListOf<String>()
    private val strava by lazy { StravaClient(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleRedirect(intent)
        SyncWorker.schedule(this)
        setContent { MaterialTheme { Screen() } }
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); handleRedirect(intent) }

    private fun handleRedirect(i: Intent?) {
        val code = i?.data?.takeIf { it.scheme == "mibandstravaconnect" }?.getQueryParameter("code") ?: return
        lifecycleScope.launch { runCatching { strava.exchange(code) }.onSuccess { logs += "Strava connected" }.onFailure { logs += "${it.message}" } }
    }

    @Composable private fun Screen() {
        val hcLauncher = rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) { logs += "Health permissions: ${it.size}/${HealthConnectWriter.PERMISSIONS.size}" }
        Column(Modifier.padding(24.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("MI Band 5 Strava Connect", style = MaterialTheme.typography.headlineSmall)
            Text("Unofficial. Not affiliated with Xiaomi, Strava or Samsung.", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { startActivity(Intent(Intent.ACTION_VIEW, strava.authUri())) }) { Text(if (strava.isConnected) "Strava: reconnect" else "Connect Strava") }
            Button(onClick = { hcLauncher.launch(HealthConnectWriter.PERMISSIONS) }) { Text("Allow Health Connect (Samsung Health)") }
            Button(onClick = { lifecycleScope.launch { runCatching { SyncEngine(this@MainActivity).run { logs += it } }.onFailure { logs += "Error: ${it.message}" } } }) { Text("Sync now (demo data)") }
            logs.takeLast(8).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
