package com.syzygyhub.base.features.auth.data

import com.syzygy.services.auth.JWTAuthProvider
import com.syzygy.services.auth.TokenRefreshConfig
import com.syzygy.services.networking.NetworkError
import com.syzygyhub.base.features.auth.domain.AuthRepositoryProtocol
import com.syzygyhub.base.features.auth.domain.LoginError
import com.syzygyhub.base.features.auth.domain.Session
import com.syzygyhub.foundation.contracts.auth.AuthProvider
import com.syzygyhub.foundation.contracts.auth.AuthState
import com.syzygyhub.foundation.contracts.auth.AuthToken
import com.syzygyhub.foundation.contracts.network.NetworkClientProtocol
import com.syzygyhub.foundation.contracts.network.NetworkMethod
import com.syzygyhub.foundation.contracts.network.NetworkRequest
import com.syzygyhub.foundation.contracts.storage.StorageProvider
import com.syzygyhub.foundation.errors.SyzygyErrorCode
import com.syzygyhub.foundation.primitives.time.SyzygyTimestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Login, session restore and logout against `{base}/auth/...`, with tokens kept by
 * [JWTAuthProvider] in [storage].
 *
 * @param baseUrl `null` when no API is configured; login is then refused.
 * @param transport Sends login, refresh and logout without adding credentials.
 * @param scope Outlives the screens; runs the best-effort server logout.
 */
class AuthRepository(
    private val baseUrl: String?,
    private val transport: NetworkClientProtocol,
    storage: StorageProvider,
    private val scope: CoroutineScope,
    override val isDemoMode: Boolean = false,
) : AuthRepositoryProtocol {
    private val jwt =
        JWTAuthProvider(
            storage = storage,
            refreshConfig = baseUrl?.let { TokenRefreshConfig("$it/auth/refresh") },
            refreshClient = transport,
        )

    /** Use this for authenticated requests. A refresh rejected with 400 or 401 signs out. */
    val authProvider: AuthProvider = jwt

    private val restored = MutableStateFlow(false)

    override val session: StateFlow<Session> =
        combine(jwt.state, restored) { state, isRestored ->
            when {
                !isRestored -> Session.LOADING
                state is AuthState.Unauthenticated -> Session.SIGNED_OUT
                else -> Session.SIGNED_IN
            }
        }.stateIn(scope, SharingStarted.Eagerly, Session.LOADING)

    /**
     * Loads the stored session; works offline. An expired token is refreshed by the first
     * authenticated request, not here.
     */
    suspend fun restore() {
        jwt.restore()
        val state = jwt.state.value
        val cannotRefresh = state is AuthState.Expired && state.authToken.refreshToken == null
        if (cannotRefresh || baseUrl == null) signOutLocally()
        restored.value = true
    }

    override suspend fun login(
        email: String,
        password: String,
    ): LoginError? {
        val base = baseUrl ?: return LoginError.NOT_CONFIGURED
        val body = JSONObject().put("email", email).put("password", password).toString()
        return try {
            val response =
                transport.execute(
                    NetworkRequest(
                        url = "$base/auth/login",
                        method = NetworkMethod.POST,
                        headers = mapOf("Content-Type" to "application/json", "Accept" to "application/json"),
                        body = body.toByteArray(Charsets.UTF_8),
                    ),
                )
            if (!response.isSuccess) return errorForStatus(response.statusCode)
            val token = parseToken(response.data.decodeToString()) ?: return LoginError.SERVER
            jwt.authenticate(token)
            jwt.awaitPendingWrites()
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: NetworkError) {
            val status = e.statusCode
            when {
                status != null -> errorForStatus(status)
                e.code == SyzygyErrorCode.networkUnavailable || e.code == SyzygyErrorCode.timeout -> LoginError.OFFLINE
                else -> LoginError.SERVER
            }
        } catch (_: Exception) {
            LoginError.SERVER
        }
    }

    override suspend fun logout() {
        val accessToken = jwt.state.value.token?.accessToken
        signOutLocally()
        val base = baseUrl ?: return
        if (accessToken == null) return
        scope.launch {
            try {
                transport.execute(
                    NetworkRequest(
                        url = "$base/auth/logout",
                        method = NetworkMethod.POST,
                        headers = mapOf("Authorization" to "Bearer $accessToken"),
                    ),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Best effort: the local session is already gone.
            }
        }
    }

    private suspend fun signOutLocally() {
        jwt.signOut()
        jwt.awaitPendingWrites()
    }

    private fun errorForStatus(status: Int): LoginError =
        if (status in WRONG_CREDENTIAL_STATUSES) LoginError.WRONG_CREDENTIALS else LoginError.SERVER

    private fun parseToken(body: String): AuthToken? {
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return null
        val access = json.optString("access_token")
        if (access.isEmpty()) return null
        val expiresIn = json.optLong("expires_in", 0)
        return AuthToken(
            accessToken = access,
            refreshToken = json.optString("refresh_token").ifEmpty { null },
            expiresAt =
                expiresIn.takeIf { it > 0 }?.let { SyzygyTimestamp(System.currentTimeMillis() + it * MILLIS) },
        )
    }

    private companion object {
        val WRONG_CREDENTIAL_STATUSES = setOf(400, 401, 403)
        const val MILLIS = 1000
    }
}
