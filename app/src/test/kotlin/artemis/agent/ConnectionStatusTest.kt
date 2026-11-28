package artemis.agent

import android.view.View
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.core.spec.style.scopes.DescribeSpecContainerScope
import io.kotest.datatest.withData
import io.kotest.engine.names.WithDataTestName
import io.kotest.matchers.equals.shouldBeEqual

class ConnectionStatusTest :
    DescribeSpec(
        {
            describe("ConnectionStatus") {
                withData(ConnectionStatusTestCase.entries) { it.run { test() } }
            }
        },
    )

private enum class ConnectionStatusTestCase(
    private val status: ConnectionStatus,
    @all:StringRes private val expectedStringId: Int,
    private val expectedIsIdle: Boolean,
    @all:ColorRes private val expectedColor: Int,
    private val expectedSpinnerVisibility: Int,
) : WithDataTestName {
    NOT_CONNECTED(
        ConnectionStatus.NotConnected,
        R.string.not_connected,
        true,
        R.color.notConnected,
        View.GONE,
    ),
    CONNECTING(
        ConnectionStatus.Connecting,
        R.string.connecting,
        false,
        R.color.connecting,
        View.VISIBLE,
    ),
    CONNECTED(ConnectionStatus.Connected, R.string.connected, false, R.color.connected, View.GONE),
    FAILED(
        ConnectionStatus.Failed,
        R.string.failed_to_connect,
        true,
        R.color.failedToConnect,
        View.GONE,
    ),
    HEARTBEAT_LOST(
        ConnectionStatus.HeartbeatLost,
        R.string.connection_lost,
        false,
        R.color.heartbeatLost,
        View.GONE,
    );

    override fun dataTestName(): String = status.toString()

    suspend fun DescribeSpecContainerScope.test() {
        it("Matches string ID") { status.stringId shouldBeEqual expectedStringId }
        it("Is idle: $expectedIsIdle") { status.isIdle shouldBeEqual expectedIsIdle }
        it("Matches color ID") { status.color shouldBeEqual expectedColor }
        it("Specifies spinner visibility") {
            status.spinnerVisibility shouldBeEqual expectedSpinnerVisibility
        }
    }
}
