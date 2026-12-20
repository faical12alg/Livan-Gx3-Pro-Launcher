@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package app.carhub.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.carhub.data.AppSettings
import app.carhub.data.Transmission

private const val LAST_STEP = 4

@Composable
fun SetupScreen(initial: AppSettings, onFinish: (AppSettings) -> Unit) {
    var s by remember { mutableStateOf(initial) }
    var step by remember { mutableIntStateOf(0) }

    val canNext = when (step) {
        0 -> s.carModel.isNotBlank()
        2 -> s.displayName.isNotBlank()
        else -> true
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Set up your car screen  (${step + 1}/${LAST_STEP + 1})", style = MaterialTheme.typography.headlineSmall)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 16.dp)) {
            when (step) {
                0 -> {
                    SectionTitle("Car model")
                    OutlinedTextField(
                        value = s.carModel,
                        onValueChange = { s = s.copy(carModel = it) },
                        label = { Text("e.g. make and model") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                1 -> {
                    SectionTitle("Transmission")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = s.transmission == Transmission.AUTOMATIC,
                            onClick = { s = s.copy(transmission = Transmission.AUTOMATIC) },
                            label = { Text("Automatic") }
                        )
                        FilterChip(
                            selected = s.transmission == Transmission.MANUAL,
                            onClick = { s = s.copy(transmission = Transmission.MANUAL, isCvt = false) },
                            label = { Text("Manual") }
                        )
                    }
                    if (s.transmission == Transmission.AUTOMATIC) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                            Checkbox(checked = s.isCvt, onCheckedChange = { s = s.copy(isCvt = it) })
                            Text("It's a CVT (shows the large speed dashboard)")
                        }
                    }
                }
                2 -> {
                    SectionTitle("Name shown on the car screen")
                    OutlinedTextField(
                        value = s.displayName,
                        onValueChange = { s = s.copy(displayName = it) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                3 -> AppearanceSection(s) { s = it }
                4 -> ModulesSection(s) { s = it }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (step > 0) OutlinedButton(onClick = { step-- }) { Text("Back") } else Spacer(Modifier.height(1.dp))
            Button(
                enabled = canNext,
                onClick = { if (step < LAST_STEP) step++ else onFinish(s) }
            ) { Text(if (step < LAST_STEP) "Next" else "Finish") }
        }
    }
}
