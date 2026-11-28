package artemis.agent

import android.view.View
import androidx.annotation.ColorRes
import androidx.annotation.StringRes

sealed class ConnectionStatus(
    @all:StringRes val stringId: Int,
    val isIdle: Boolean,
    @all:ColorRes val color: Int,
    val spinnerVisibility: Int = View.GONE,
) {
    data object NotConnected : ConnectionStatus(R.string.not_connected, true, R.color.notConnected)

    data object Connecting :
        ConnectionStatus(R.string.connecting, false, R.color.connecting, View.VISIBLE)

    data object Connected : ConnectionStatus(R.string.connected, false, R.color.connected)

    data object Failed : ConnectionStatus(R.string.failed_to_connect, true, R.color.failedToConnect)

    data object HeartbeatLost :
        ConnectionStatus(R.string.connection_lost, false, R.color.heartbeatLost)
}
