package app.carhub.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.carhub.data.AppSettings
import app.carhub.data.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class Screen { HOME, DASHBOARD, PRAYER, CUSTOMIZE }

val AccentPalette = listOf(
    0xFF2DD4BF, 0xFF60A5FA, 0xFFF59E0B, 0xFFF43F5E, 0xFFA78BFA, 0xFF22C55E
)

@Composable
fun AppTheme(s: AppSettings, content: @Composable () -> Unit) {
    val dark = when (s.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val accent = Color(s.accentColor)
    val scheme = if (dark) darkColorScheme(primary = accent, secondary = accent, onPrimary = Color.Black)
    else lightColorScheme(primary = accent, secondary = accent, onPrimary = Color.Black)
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
fun Wallpaper(uri: String?, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, uri) {
        value = if (uri == null) null else withContext(Dispatchers.IO) {
            runCatching {
                ctx.contentResolver.openInputStream(Uri.parse(uri))?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 2 })
                }?.asImageBitmap()
            }.getOrNull()
        }
    }
    bmp?.let { Image(it, null, modifier, contentScale = ContentScale.Crop, alpha = 0.35f) }
}

@Composable
fun StatusPill(label: String, on: Boolean) {
    val c = if (on) Color(0xFF22C55E) else Color(0xFFEF4444)
    Surface(shape = RoundedCornerShape(50), color = c.copy(alpha = 0.18f)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).background(c, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text("$label ${if (on) "on" else "off"}", style = MaterialTheme.typography.labelLarge)
        }
    }
}
