package app.carhub.status

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class DeviceStatus(val bluetooth: Boolean, val wifi: Boolean, val location: Boolean)

fun readDeviceStatus(ctx: Context): DeviceStatus {
    val app = ctx.applicationContext
    val bt = app.getSystemService(BluetoothManager::class.java)?.adapter?.isEnabled == true
    val wifi = app.getSystemService(WifiManager::class.java)?.isWifiEnabled == true
    val lm = app.getSystemService(LocationManager::class.java)
    val loc = lm != null && LocationManagerCompat.isLocationEnabled(lm)
    return DeviceStatus(bt, wifi, loc)
}

fun deviceStatusFlow(ctx: Context): Flow<DeviceStatus> = callbackFlow {
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) { trySend(readDeviceStatus(ctx)) }
    }
    val filter = IntentFilter().apply {
        addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
        addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
        addAction(LocationManager.MODE_CHANGED_ACTION)
    }
    ContextCompat.registerReceiver(ctx, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
    trySend(readDeviceStatus(ctx))
    awaitClose { ctx.unregisterReceiver(receiver) }
}

fun hasLocationPermission(ctx: Context): Boolean =
    ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

/** GPS ground speed in km/h (null when no fix). Needs no dongle and no network. */
@SuppressLint("MissingPermission")
fun speedFlow(ctx: Context): Flow<Float?> = callbackFlow {
    val lm = ctx.getSystemService(LocationManager::class.java)
    if (lm == null || !hasLocationPermission(ctx)) {
        trySend(null)
        awaitClose { }
        return@callbackFlow
    }
    val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            trySend(if (location.hasSpeed()) location.speed * 3.6f else null)
        }
    }
    try {
        lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, listener, Looper.getMainLooper())
    } catch (e: Exception) {
        trySend(null)
    }
    awaitClose { lm.removeUpdates(listener) }
}

@SuppressLint("MissingPermission")
fun lastKnownLocation(ctx: Context): Location? {
    if (!hasLocationPermission(ctx)) return null
    val lm = ctx.getSystemService(LocationManager::class.java) ?: return null
    return listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
        .maxByOrNull { it.time }
}
