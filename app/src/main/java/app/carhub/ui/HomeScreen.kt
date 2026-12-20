@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package app.carhub.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.carhub.data.AppSettings
import app.carhub.data.Module
import app.carhub.link.LinkState
import app.carhub.link.LinkStatus
import app.carhub.link.Transport
import app.carhub.status.DeviceStatus
import app.carhub.status.hasLocationPermission

@Composable
fun HomeScreen(
    s: AppSettings,
    status: DeviceStatus,
    link: LinkStatus,
    transport: Transport,
    onTransport: (Transport) -> Unit,
    onConnect: () -> Unit,
    onOpen: (Screen) -> Unit
) {
    val ctx = LocalContext.current
    var hasLoc by remember { mutableStateOf(hasLocationPermission(ctx)) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasLoc = it }

    val missing = buildList {
        if (transport == Transport.WIFI_DIRECT && !status.wifi) add("Turn on Wi-Fi")
        if (transport == Transport.WIFI_DIRECT && !status.location) add("Turn on Location (needed to find the car)")
        if (!status.bluetooth) add("Turn on Bluetooth (calls and media)")
    }
    val busy = link.state == LinkState.SEARCHING || link.state == LinkState.CONNECTED

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(Modifier.height(24.dp))
            Text(s.displayName, style = MaterialTheme.typography.headlineMedium)
            Text(link.message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            Button(onClick = onConnect, shape = CircleShape, modifier = Modifier.size(190.dp)) {
                Text(
                    when (link.state) {
                        LinkState.IDLE, LinkState.ERROR -> "Connect"
                        LinkState.SEARCHING -> "Searching...\nTap to stop"
                        LinkState.CONNECTED -> "Disconnect"
                    },
                    fontSize = 22.sp, textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Transport.values().forEach { t ->
                    FilterChip(selected = transport == t, enabled = !busy, onClick = { onTransport(t) }, label = { Text(t.label) })
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill("Bluetooth", status.bluetooth)
                StatusPill("Wi-Fi", status.wifi)
            }
            Spacer(Modifier.height(8.dp))
            StatusPill("Location", status.location)
            missing.forEach { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp)) }
            if (!hasLoc) {
                OutlinedButton(
                    onClick = { permLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION) },
                    modifier = Modifier.padding(top = 8.dp)
                ) { Text("Allow location access") }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onOpen(Screen.DASHBOARD) }) { Text("Dashboard") }
                OutlinedButton(onClick = { onOpen(Screen.CUSTOMIZE) }) { Text("Customize") }
            }
            Spacer(Modifier.height(16.dp))
        }
        items(s.enabledModules.toList().sortedBy { it.ordinal }.chunked(2)) { row ->
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { m ->
                    ElevatedCard(
                        onClick = {
                            if (m == Module.PRAYER) onOpen(Screen.PRAYER)
                            else Toast.makeText(ctx, "${m.label}: not built yet", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(m.label, Modifier.padding(20.dp).fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
