package com.syzygyhub.base.di

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.syzygy.ai.contracts.llm.LLMMessage
import com.syzygy.ai.contracts.llm.LLMProvider
import com.syzygy.ai.contracts.llm.LLMRequest
import com.syzygy.ai.contracts.llm.Role
import com.syzygy.services.testing.InMemoryStorageProvider
import com.syzygyhub.base.FakeConnectivity
import com.syzygyhub.base.FakeTransport
import com.syzygyhub.base.config.API_BASE_URL
import com.syzygyhub.base.config.AppConfig
import com.syzygyhub.base.navigation.Navigator
import com.syzygyhub.base.navigation.Routes
import com.syzygyhub.core.configuration.ConfigRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DIGraphTest {
    private val transport = FakeTransport()

    private fun appModule(baseUrl: String = "") =
        AppModule(
            context = ApplicationProvider.getApplicationContext<Context>(),
            config = AppConfig(baseUrl, "test"),
            storage = { InMemoryStorageProvider() },
            secureStorage = { InMemoryStorageProvider() },
            connectivity = { FakeConnectivity() },
            transport = transport,
        )

    @Test
    fun `every registered type resolves, with and without a base URL`() =
        runBlocking {
            listOf("", "https://api.example.test").forEach { baseUrl ->
                val module = appModule(baseUrl)
                assertTrue(module.registeredTypes.isNotEmpty())
                module.registeredTypes.forEach { type ->
                    assertTrue(type.simpleName, type.isInstance(module.container.resolve(type)))
                }
            }
        }

    @Test
    fun `start opens the start screen and sends nothing`() =
        runBlocking {
            val module = appModule()
            module.start()

            val navigator = module.container.resolve(Navigator::class)
            assertEquals(Routes.START, navigator.destination.value.route)
            assertEquals("", module.container.resolve(ConfigRegistry::class).get(API_BASE_URL))
            assertTrue(transport.requests.isEmpty())
        }

    @Test
    fun `the AI provider is the fake one and answers without a network`() =
        runBlocking {
            val llm = appModule().container.resolve(LLMProvider::class)
            val reply = llm.complete(LLMRequest(listOf(LLMMessage(Role.USER, "Hello")), model = "fake"))

            assertEquals("fake", reply.providerName)
            assertTrue(transport.requests.isEmpty())
        }
}
