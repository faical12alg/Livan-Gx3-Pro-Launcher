package app.carhub.link

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class Transport(val label: String) {
    WIFI_DIRECT("Wi-Fi Direct"),
    USB("USB")
}

enum class LinkState { IDLE, SEARCHING, CONNECTED, ERROR }

data class LinkStatus(val state: LinkState = LinkState.IDLE, val message: String = "Not connected")

/** Optional OBD values. All null until an adapter-backed source is implemented. */
data class ObdData(
    val rpm: Int? = null,
    val coolantC: Int? = null,
    val throttlePct: Int? = null,
    val batteryV: Float? = null
)

/**
 * The seam where the real CarbitLink / EasyConn projection layer plugs in.
 * Implement this against a licensed fork of Headlink or AuroLink.
 */
interface CarLink {
    val status: StateFlow<LinkStatus>
    fun connect(transport: Transport)
    fun disconnect()
}

/** Honest placeholder: it never pretends to connect. */
class StubCarLink(private val scope: CoroutineScope) : CarLink {
    private val _status = MutableStateFlow(LinkStatus())
    override val status: StateFlow<LinkStatus> = _status.asStateFlow()
    private var job: Job? = null

    override fun connect(transport: Transport) {
        job?.cancel()
        job = scope.launch {
            _status.value = LinkStatus(LinkState.SEARCHING, "Looking for the car screen over ${transport.label}...")
            delay(1500)
            _status.value = LinkStatus(LinkState.ERROR, "Connection layer not implemented yet")
        }
    }

    override fun disconnect() {
        job?.cancel()
        _status.value = LinkStatus()
    }
}
