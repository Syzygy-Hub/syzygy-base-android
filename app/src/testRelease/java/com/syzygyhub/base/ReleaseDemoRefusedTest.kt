package com.syzygyhub.base

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.syzygy.services.testing.InMemoryStorageProvider
import com.syzygyhub.base.config.AppConfig
import com.syzygyhub.base.demo.demoBackend
import com.syzygyhub.base.di.AppModule
import com.syzygyhub.base.features.auth.domain.AuthRepositoryProtocol
import com.syzygyhub.base.features.auth.domain.LoginError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReleaseDemoRefusedTest {
    @Test
    fun `release has no demo backend and refuses the demo credentials`() =
        runBlocking {
            assertNull(demoBackend())
            val module =
                AppModule(
                    context = ApplicationProvider.getApplicationContext<Context>(),
                    config = AppConfig("", "prod"),
                    storage = { InMemoryStorageProvider() },
                )
            module.start()
            val auth = module.container.resolve(AuthRepositoryProtocol::class)
            assertFalse(auth.isDemoMode)
            assertEquals(LoginError.NOT_CONFIGURED, auth.login("demo@syzygy.dev", "demo1234"))
        }
}
