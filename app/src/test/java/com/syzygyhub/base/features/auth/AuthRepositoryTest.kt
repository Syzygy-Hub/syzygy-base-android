package com.syzygyhub.base.features.auth

import com.syzygy.services.networking.AuthenticatedNetworkClient
import com.syzygy.services.testing.InMemoryStorageProvider
import com.syzygyhub.base.BASE
import com.syzygyhub.base.FakeTransport
import com.syzygyhub.base.features.auth.data.AuthRepository
import com.syzygyhub.base.features.auth.domain.LoginError
import com.syzygyhub.base.features.auth.domain.Session
import com.syzygyhub.foundation.contracts.network.NetworkMethod
import com.syzygyhub.foundation.contracts.network.NetworkRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class AuthRepositoryTest {
    private val transport = FakeTransport()
    private val storage = InMemoryStorageProvider()

    private val scope = CoroutineScope(Dispatchers.Unconfined)

    private fun repository(baseUrl: String? = BASE) = AuthRepository(baseUrl, transport, storage, scope)

    private suspend fun AuthRepository.await(expected: Session) {
        withTimeout(TIMEOUT_MILLIS) { session.first { it == expected } }
    }

    private suspend fun signedIn(): AuthRepository {
        val auth = repository()
        auth.restore()
        assertNull(auth.login("a@b.co", "secret"))
        auth.await(Session.SIGNED_IN)
        return auth
    }

    private suspend fun AuthRepository.callApi() {
        val client = AuthenticatedNetworkClient(transport, authProvider, listOf("api.example.test"))
        runCatching { client.execute(NetworkRequest("$BASE/me", NetworkMethod.GET)) }
    }

    @Test
    fun `login posts JSON and signs in`() =
        runBlocking {
            signedIn()
            val request = transport.requests.single()
            assertEquals("$BASE/auth/login", request.url)
            assertEquals("""{"email":"a@b.co","password":"secret"}""", request.body?.decodeToString())
        }

    @Test
    fun `wrong password stays signed out`() =
        runBlocking {
            transport.loginStatus = 401
            val auth = repository()
            auth.restore()
            assertEquals(LoginError.WRONG_CREDENTIALS, auth.login("a@b.co", "nope"))
            auth.await(Session.SIGNED_OUT)
        }

    @Test
    fun `offline and server errors are told apart`() =
        runBlocking {
            val auth = repository()
            transport.offline = true
            assertEquals(LoginError.OFFLINE, auth.login("a@b.co", "secret"))
            transport.offline = false
            transport.loginStatus = 500
            assertEquals(LoginError.SERVER, auth.login("a@b.co", "secret"))
        }

    @Test
    fun `session is restored offline`() =
        runBlocking {
            signedIn()
            transport.offline = true
            val relaunched = repository()
            assertEquals(Session.LOADING, relaunched.session.value)
            relaunched.restore()
            relaunched.await(Session.SIGNED_IN)
        }

    @Test
    fun `rejected refresh signs out`() =
        runBlocking {
            val auth = signedIn()
            transport.refreshStatus = 401
            auth.callApi()
            auth.await(Session.SIGNED_OUT)
        }

    @Test
    fun `refresh failing on the server keeps the session`() =
        runBlocking {
            val auth = signedIn()
            transport.refreshStatus = 500
            auth.callApi()
            assertEquals("$BASE/auth/refresh", transport.requests.last().url)
            auth.await(Session.SIGNED_IN)
        }

    @Test
    fun `refresh failing offline keeps the session`() =
        runBlocking {
            val auth = signedIn()
            transport.offline = true
            assertEquals(false, auth.authProvider.refreshToken())
            auth.await(Session.SIGNED_IN)
        }

    @Test
    fun `refresh uses the form encoded endpoint`() =
        runBlocking {
            val auth = signedIn()
            assertTrue(auth.authProvider.refreshToken())
            val request = transport.requests.last()
            assertEquals("$BASE/auth/refresh", request.url)
            assertEquals("grant_type=refresh_token&refresh_token=refresh", request.body?.decodeToString())
            auth.await(Session.SIGNED_IN)
        }

    @Test
    fun `logout tells the server`() =
        runBlocking {
            val auth = signedIn()
            auth.logout()
            auth.await(Session.SIGNED_OUT)
            val request = transport.requests.last()
            assertEquals("$BASE/auth/logout", request.url)
            assertEquals("Bearer access", request.headers["Authorization"])
        }

    @Test
    fun `logout offline still signs out and forgets the session`() =
        runBlocking {
            val auth = signedIn()
            transport.offline = true
            auth.logout()
            auth.await(Session.SIGNED_OUT)
            val relaunched = repository()
            relaunched.restore()
            relaunched.await(Session.SIGNED_OUT)
        }

    @Test
    fun `no base URL refuses login and sends nothing`() =
        runBlocking {
            val auth = repository(baseUrl = null)
            auth.restore()
            assertEquals(LoginError.NOT_CONFIGURED, auth.login("demo@syzygy.dev", "demo1234"))
            assertTrue(transport.requests.isEmpty())
        }

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
