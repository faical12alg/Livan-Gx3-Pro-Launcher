@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package app.carhub.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.carhub.data.AppSettings
import app.carhub.prayer.PrayerMethod

@Composable
fun CustomizeScreen(s: AppSettings, onChange: (AppSettings) -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf(s.displayName) }
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Customize", style = MaterialTheme.typography.headlineSmall)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            SectionTitle("Name on the car screen")
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; if (it.isNotBlank()) onChange(s.copy(displayName = it)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            SectionTitle("Speed unit")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("mph")
                Switch(checked = s.speedUnitKmh, onCheckedChange = { onChange(s.copy(speedUnitKmh = it)) }, modifier = Modifier.padding(horizontal = 8.dp))
                Text("km/h")
            }
            SectionTitle("Prayer calculation method")
            PrayerMethod.values().forEach { m ->
                Row(Modifier.fillMaxWidth().clickable { onChange(s.copy(prayerMethod = m)) }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = s.prayerMethod == m, onClick = null)
                    Text(m.label, Modifier.padding(start = 8.dp))
                }
            }
            AppearanceSection(s, onChange)
            ModulesSection(s, onChange)
        }
    }
}
