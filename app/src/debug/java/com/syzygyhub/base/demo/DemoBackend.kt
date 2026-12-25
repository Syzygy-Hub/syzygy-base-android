package com.syzygyhub.base.demo

import com.syzygyhub.foundation.contracts.network.NetworkClientProtocol
import com.syzygyhub.foundation.contracts.network.NetworkRequest
import com.syzygyhub.foundation.contracts.network.NetworkResponse
import org.json.JSONObject
import java.util.UUID

private const val DEMO_EMAIL = "demo@syzygy.dev"
private const val DEMO_PASSWORD = "demo1234"

/** The in-app backend used by debug builds that have no API base URL. */
fun demoBackend(): NetworkClientProtocol? = DemoBackend()

private class DemoBackend : NetworkClientProtocol {
    override suspend fun execute(request: NetworkRequest): NetworkResponse =
        when {
            request.url.endsWith("/auth/login") -> if (isDemoUser(request)) tokens() else respond(401)
            request.url.endsWith("/auth/refresh") -> tokens()
            request.url.endsWith("/auth/logout") -> respond(204)
            else -> respond(404)
        }

    override fun dispose() = Unit

    private fun isDemoUser(request: NetworkRequest): Boolean {
        val body = JSONObject(request.body?.decodeToString().orEmpty())
        return body.optString("email") == DEMO_EMAIL && body.optString("password") == DEMO_PASSWORD
    }

    private fun tokens(): NetworkResponse =
        respond(
            200,
            JSONObject()
                .put("access_token", "demo-access-${UUID.randomUUID()}")
                .put("refresh_token", "demo-refresh-${UUID.randomUUID()}")
                .put("expires_in", 3600)
                .toString(),
        )

    private fun respond(
        status: Int,
        body: String = "",
    ) = NetworkResponse(status, body.toByteArray(Charsets.UTF_8), emptyMap())
}
