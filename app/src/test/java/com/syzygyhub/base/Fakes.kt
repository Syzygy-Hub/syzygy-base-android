package com.syzygyhub.base

import com.syzygy.services.networking.NetworkError
import com.syzygyhub.foundation.contracts.network.NetworkClientProtocol
import com.syzygyhub.foundation.contracts.network.NetworkRequest
import com.syzygyhub.foundation.contracts.network.NetworkResponse
import com.syzygyhub.foundation.errors.SyzygyErrorCode

const val BASE = "https://api.example.test"

/** A transport whose answers each test chooses. */
class FakeTransport(
    var offline: Boolean = false,
    var loginStatus: Int = 200,
    var refreshStatus: Int = 200,
) : NetworkClientProtocol {
    val requests = mutableListOf<NetworkRequest>()

    override suspend fun execute(request: NetworkRequest): NetworkResponse {
        requests.add(request)
        if (offline) throw NetworkError(SyzygyErrorCode.networkUnavailable, "Request failed")
        val status =
            when (request.url.removePrefix(BASE)) {
                "/auth/login" -> loginStatus
                "/auth/refresh" -> refreshStatus
                "/auth/logout" -> 204
                else -> 401
            }
        val body =
            if (status == 200) """{"access_token":"access","refresh_token":"refresh","expires_in":3600}""" else ""
        return NetworkResponse(status, body.toByteArray(), emptyMap())
    }

    override fun dispose() = Unit
}
