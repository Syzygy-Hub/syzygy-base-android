package com.syzygyhub.base

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.syzygy.services.testing.InMemoryStorageProvider
import com.syzygyhub.base.config.AppConfig
import com.syzygyhub.base.di.AppModule
import com.syzygyhub.base.features.auth.domain.AuthRepositoryProtocol
import com.syzygyhub.base.features.auth.domain.LoginError
import com.syzygyhub.base.features.auth.domain.Session
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DemoModeTest {
    private val storage = InMemoryStorageProvider()

    private suspend fun launchApp(baseUrl: String = ""): AuthRepositoryProtocol {
        val module =
            AppModule(
                context = ApplicationProvider.getApplicationContext<Context>(),
                config = AppConfig(baseUrl, "dev"),
                storage = { storage },
            )
        module.start()
        return module.container.resolve(AuthRepositoryProtocol::class)
    }

    private suspend fun AuthRepositoryProtocol.await(expected: Session) {
        withTimeout(5_000) { session.first { it == expected } }
    }

    @Test
    fun `demo credentials sign in, persist and sign out`() =
        runBlocking {
            val auth = launchApp()
            assertTrue(auth.isDemoMode)
            assertNull(auth.login("demo@syzygy.dev", "demo1234"))
            auth.await(Session.SIGNED_IN)
            val relaunched = launchApp()
            relaunched.await(Session.SIGNED_IN)
            relaunched.logout()
            relaunched.await(Session.SIGNED_OUT)
        }

    @Test
    fun `any other credentials are refused`() =
        runBlocking {
            val auth = launchApp()
            assertEquals(LoginError.WRONG_CREDENTIALS, auth.login("demo@syzygy.dev", "demo12345"))
            assertEquals(LoginError.WRONG_CREDENTIALS, auth.login("Demo@syzygy.dev", "demo1234"))
        }

    @Test
    fun `a configured base URL turns demo mode off`() =
        runBlocking {
            assertFalse(launchApp("https://api.example.test").isDemoMode)
        }
}
