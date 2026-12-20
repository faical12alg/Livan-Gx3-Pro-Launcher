@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package app.carhub.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.carhub.data.AppSettings
import app.carhub.data.Module
import app.carhub.data.ThemeMode

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
}

/** Theme mode, accent color and wallpaper. Shared by the setup wizard and Customize. */
@Composable
fun AppearanceSection(s: AppSettings, onChange: (AppSettings) -> Unit) {
    val ctx = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            onChange(s.copy(wallpaperUri = uri.toString()))
        }
    }
    Column {
        SectionTitle("Theme")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.values().forEach { m ->
                FilterChip(
                    selected = s.themeMode == m,
                    onClick = { onChange(s.copy(themeMode = m)) },
                    label = { Text(m.name.lowercase().replaceFirstChar { it.uppercase() }) }
                )
            }
        }
        SectionTitle("Accent color")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccentPalette.forEach { c ->
                val selected = s.accentColor == c
                Box(
                    Modifier.size(40.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .clickable { onChange(s.copy(accentColor = c)) }
                ) {
                    if (selected) Text("✓", Modifier.align(Alignment.Center), color = Color.Black)
                }
            }
        }
        SectionTitle("Wallpaper")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Choose image") }
            if (s.wallpaperUri != null) {
                OutlinedButton(onClick = { onChange(s.copy(wallpaperUri = null)) }) { Text("Remove") }
            }
        }
    }
}

/** Which tiles appear on the home grid and on the car screen. */
@Composable
fun ModulesSection(s: AppSettings, onChange: (AppSettings) -> Unit) {
    Column {
        SectionTitle("Icons shown")
        Module.values().forEach { m ->
            val on = m in s.enabledModules
            Row(
                Modifier.fillMaxWidth()
                    .clickable { onChange(s.copy(enabledModules = if (on) s.enabledModules - m else s.enabledModules + m)) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = on, onCheckedChange = null)
                Spacer(Modifier.width(8.dp))
                Text(m.label)
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
