package app.carhub.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.carhub.data.AppSettings
import app.carhub.data.SettingsRepo
import app.carhub.link.LinkState
import app.carhub.link.StubCarLink
import app.carhub.link.Transport
import app.carhub.status.deviceStatusFlow
import app.carhub.status.readDeviceStatus
import kotlinx.coroutines.launch

@Composable
fun CarHubApp(repo: SettingsRepo) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val loaded by repo.settings.collectAsStateWithLifecycle<AppSettings, AppSettings?>(initialValue = null)
    val s = loaded ?: return

    val save: (AppSettings) -> Unit = { scope.launch { repo.save(it) } }
    val link = remember { StubCarLink(scope) }
    val linkStatus by link.status.collectAsStateWithLifecycle()
    val deviceFlow = remember { deviceStatusFlow(ctx) }
    val status by deviceFlow.collectAsStateWithLifecycle(initialValue = readDeviceStatus(ctx))

    var transport by rememberSaveable { mutableStateOf(Transport.WIFI_DIRECT) }
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }

    AppTheme(s) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Wallpaper(s.wallpaperUri, Modifier.fillMaxSize())
            if (!s.setupDone) {
                SetupScreen(s) { save(it.copy(setupDone = true)) }
            } else when (screen) {
                Screen.HOME -> HomeScreen(
                    s, status, linkStatus, transport, { transport = it },
                    onConnect = {
                        if (linkStatus.state == LinkState.IDLE || linkStatus.state == LinkState.ERROR) link.connect(transport)
                        else link.disconnect()
                    },
                    onOpen = { screen = it }
                )
                Screen.DASHBOARD -> DashboardScreen(s) { screen = Screen.HOME }
                Screen.PRAYER -> PrayerScreen(s) { screen = Screen.HOME }
                Screen.CUSTOMIZE -> CustomizeScreen(s, save) { screen = Screen.HOME }
            }
        }
    }
}
