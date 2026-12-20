@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package app.carhub.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.carhub.data.AppSettings
import app.carhub.data.Transmission
import app.carhub.link.ObdData
import app.carhub.status.hasLocationPermission
import app.carhub.status.speedFlow

@Composable
fun DashboardScreen(s: AppSettings, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var granted by remember { mutableStateOf(hasLocationPermission(ctx)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }

    val speedKmh by produceState<Float?>(null, granted) {
        if (granted) speedFlow(ctx).collect { value = it }
    }
    val obd = ObdData() // TODO: fed by an OBD adapter source; all values stay "--" until then

    val auto = s.transmission == Transmission.AUTOMATIC
    val gears = if (auto) listOf("P", "R", "N", "D", "S") else listOf("R", "N", "1", "2", "3", "4", "5", "6")
    var gear by rememberSaveable { mutableStateOf(if (auto) "P" else "N") }

    val shown = speedKmh?.let { if (s.speedUnitKmh) it else it * 0.621371f }
    val speedText = shown?.let { Math.round(it).toString() } ?: "--"

    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(s.displayName, style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        if (s.isCvt) Text("CVT", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

        Spacer(Modifier.height(12.dp))
        Text(speedText, fontSize = 128.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(if (s.speedUnitKmh) "km/h" else "mph", style = MaterialTheme.typography.titleMedium)
        if (!granted) {
            OutlinedButton(
                onClick = { launcher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION) },
                modifier = Modifier.padding(top = 8.dp)
            ) { Text("Allow location for GPS speed") }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            gears.forEach { g ->
                val sel = g == gear
                Text(
                    g,
                    fontSize = 34.sp,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
                    modifier = Modifier.clickable { gear = g }
                )
            }
        }
        Text(
            "Gear is set by tapping. Automatic detection needs an OBD adapter.",
            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Readout("RPM", obd.rpm?.toString(), Modifier.weight(1f))
            Readout("Engine temp", obd.coolantC?.let { "$it °C" }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Readout("Throttle load", obd.throttlePct?.let { "$it %" }, Modifier.weight(1f))
            Readout("Battery", obd.batteryV?.let { "%.1f V".format(it) }, Modifier.weight(1f))
        }
        Text(
            "Live engine data needs a Bluetooth OBD (ELM327-style) adapter.",
            style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun Readout(label: String, value: String?, modifier: Modifier) {
    ElevatedCard(modifier) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(value ?: "--", fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
