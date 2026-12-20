@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package app.carhub.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.carhub.data.AppSettings
import app.carhub.prayer.PrayerCalc
import app.carhub.status.lastKnownLocation
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun PrayerScreen(s: AppSettings, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var loc by remember { mutableStateOf(lastKnownLocation(ctx)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        loc = lastKnownLocation(ctx)
    }
    val times = loc?.let { PrayerCalc.compute(LocalDate.now(), it.latitude, it.longitude, ZoneId.systemDefault(), s.prayerMethod) }
    val fmt = DateTimeFormatter.ofPattern("HH:mm")
    val now = LocalTime.now()
    val next = times?.asList()?.firstOrNull { it.first != "Sunrise" && it.second.isAfter(now) }?.first

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Prayer times", style = MaterialTheme.typography.headlineSmall)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Text("Calculated on this phone (${s.prayerMethod.label}). Nothing leaves the device.", style = MaterialTheme.typography.bodySmall)

        when {
            loc == null -> {
                Text("A location fix is needed to calculate times.", Modifier.padding(top = 24.dp))
                Button(
                    onClick = { launcher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION) },
                    modifier = Modifier.padding(top = 12.dp)
                ) { Text("Allow location") }
                Text("If you already allowed it, open a maps app once so the phone gets a fix.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
            }
            times == null -> Text("Times can't be calculated at this latitude with this method.", Modifier.padding(top = 24.dp))
            else -> times.asList().forEach { (name, t) ->
                val isNext = name == next
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(name, fontSize = 22.sp, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground)
                    Text(t.format(fmt), fontSize = 22.sp, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground)
                }
            }
        }
    }
}
