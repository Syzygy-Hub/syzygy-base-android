package com.syzygyhub.base

import com.syzygyhub.foundation.contracts.connectivity.ConnectivityProvider
import com.syzygyhub.foundation.contracts.connectivity.ConnectivityState
import com.syzygyhub.foundation.contracts.network.NetworkClientProtocol
import com.syzygyhub.foundation.contracts.network.NetworkRequest
import com.syzygyhub.foundation.contracts.network.NetworkResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** A transport that records requests and answers 200 to each. */
class FakeTransport : NetworkClientProtocol {
    val requests = mutableListOf<NetworkRequest>()

    override suspend fun execute(request: NetworkRequest): NetworkResponse {
        requests.add(request)
        return NetworkResponse(200, ByteArray(0), emptyMap())
    }

    override fun dispose() = Unit
}

class FakeConnectivity : ConnectivityProvider {
    override val state: StateFlow<ConnectivityState> = MutableStateFlow(ConnectivityState.CONNECTED)
    override val isConnected: Boolean = true

    override fun dispose() = Unit
}
