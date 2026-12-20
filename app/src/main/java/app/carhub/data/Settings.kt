package app.carhub.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.carhub.prayer.PrayerMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Transmission { AUTOMATIC, MANUAL }
enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class Module(val label: String) {
    QURAN("Quran"),
    PRAYER("Prayer times"),
    RADIO("Live radio"),
    YOUTUBE("YouTube"),
    YOUTUBE_MUSIC("YouTube Music"),
    DRAMA_LIVE("Drama Live"),
    VOICE("Voice assistant")
}

data class AppSettings(
    val setupDone: Boolean = false,
    val carModel: String = "",
    val transmission: Transmission = Transmission.AUTOMATIC,
    val isCvt: Boolean = true,
    val displayName: String = "My Car",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentColor: Long = 0xFF2DD4BF,
    val wallpaperUri: String? = null,
    val enabledModules: Set<Module> = Module.values().toSet(),
    val speedUnitKmh: Boolean = true,
    val prayerMethod: PrayerMethod = PrayerMethod.MWL
)

private val Context.dataStore by preferencesDataStore(name = "carhub_settings")

private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
    runCatching { enumValueOf<E>(name!!) }.getOrDefault(default)

class SettingsRepo(private val context: Context) {
    private object K {
        val setupDone = booleanPreferencesKey("setup_done")
        val carModel = stringPreferencesKey("car_model")
        val transmission = stringPreferencesKey("transmission")
        val isCvt = booleanPreferencesKey("is_cvt")
        val displayName = stringPreferencesKey("display_name")
        val themeMode = stringPreferencesKey("theme_mode")
        val accent = longPreferencesKey("accent")
        val wallpaper = stringPreferencesKey("wallpaper")
        val modules = stringSetPreferencesKey("modules")
        val kmh = booleanPreferencesKey("kmh")
        val prayerMethod = stringPreferencesKey("prayer_method")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        val d = AppSettings()
        AppSettings(
            setupDone = p[K.setupDone] ?: d.setupDone,
            carModel = p[K.carModel] ?: d.carModel,
            transmission = enumOr(p[K.transmission], d.transmission),
            isCvt = p[K.isCvt] ?: d.isCvt,
            displayName = p[K.displayName] ?: d.displayName,
            themeMode = enumOr(p[K.themeMode], d.themeMode),
            accentColor = p[K.accent] ?: d.accentColor,
            wallpaperUri = p[K.wallpaper],
            enabledModules = p[K.modules]
                ?.mapNotNull { runCatching { Module.valueOf(it) }.getOrNull() }
                ?.toSet() ?: d.enabledModules,
            speedUnitKmh = p[K.kmh] ?: d.speedUnitKmh,
            prayerMethod = enumOr(p[K.prayerMethod], d.prayerMethod)
        )
    }

    suspend fun save(s: AppSettings) {
        context.dataStore.edit { p ->
            p[K.setupDone] = s.setupDone
            p[K.carModel] = s.carModel
            p[K.transmission] = s.transmission.name
            p[K.isCvt] = s.isCvt
            p[K.displayName] = s.displayName
            p[K.themeMode] = s.themeMode.name
            p[K.accent] = s.accentColor
            if (s.wallpaperUri != null) p[K.wallpaper] = s.wallpaperUri else p.remove(K.wallpaper)
            p[K.modules] = s.enabledModules.map { it.name }.toSet()
            p[K.kmh] = s.speedUnitKmh
            p[K.prayerMethod] = s.prayerMethod.name
        }
    }
}
