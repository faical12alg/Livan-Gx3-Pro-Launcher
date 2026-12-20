# CarHub (scaffold v0.1)

Phone-side app for car head units that use CarbitLink / EasyConn / QDLink.
Open this folder in Android Studio (Koala or newer), let it sync, run on a phone (Android 8+).

## Working now
- First-time setup wizard: car model, automatic/manual (+CVT), car-screen name, theme, accent color, wallpaper, icons
- Home screen: big Connect button, Wi-Fi Direct / USB choice, Bluetooth / Wi-Fi / Location indicators
- Speed dashboard (GPS speed, no dongle), P R N D S selector (tap to set), OBD readout cards
- Prayer times calculated fully offline (5 methods), next prayer highlighted
- Settings stored locally (DataStore). No INTERNET permission, no backups, no analytics

## Placeholders (not real yet)
- `link/CarLink.kt` -> `StubCarLink` never connects. This is where the CarbitLink/EasyConn
  protocol goes: fork Headlink or AuroLink (check their licenses first) and implement `CarLink`.
- `ObdData` is always empty. Real RPM / temp / throttle / battery need a Bluetooth ELM327-style adapter.
- Quran, Radio, YouTube, YouTube Music, Drama Live, Voice show "not built yet".

## Next steps
1. Implement `CarLink` over Wi-Fi Direct + USB (AOA) against a real head unit.
2. Render the dashboard to the car screen through that link (virtual display or video stream).
3. Quran: bundle an offline text + audio-free reader in assets.
4. Online modules (add INTERNET permission only then): radio streams, YouTube via official apps/intents, voice.

Versions are pinned conservatively; bump AGP/Kotlin/Compose in Android Studio as prompted.
Verify prayer times against your local official timetable before relying on them.
