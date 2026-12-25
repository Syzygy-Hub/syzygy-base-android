package com.syzygyhub.base.di

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.syzygy.services.testing.InMemoryStorageProvider
import com.syzygyhub.base.BASE
import com.syzygyhub.base.FakeTransport
import com.syzygyhub.base.config.AppConfig
import com.syzygyhub.base.features.auth.domain.AuthRepositoryProtocol
import com.syzygyhub.base.features.auth.domain.Session
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DIGraphTest {
    private val appModule =
        AppModule(
            context = ApplicationProvider.getApplicationContext<Context>(),
            config = AppConfig(BASE, "test"),
            storage = { InMemoryStorageProvider() },
            transport = FakeTransport(),
        )

    @Test
    fun `every registered type resolves`() =
        runBlocking {
            assertTrue(appModule.registeredTypes.isNotEmpty())
            appModule.registeredTypes.forEach { type ->
                assertTrue(type.simpleName, type.isInstance(appModule.container.resolve(type)))
            }
        }

    @Test
    fun `start restores the session`() =
        runBlocking {
            appModule.start()
            val auth = appModule.container.resolve(AuthRepositoryProtocol::class)
            assertEquals(Session.SIGNED_OUT, withTimeout(5_000) { auth.session.first { it != Session.LOADING } })
        }
}
