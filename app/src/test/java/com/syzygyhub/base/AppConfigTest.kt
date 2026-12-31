package com.syzygyhub.base

import com.syzygyhub.base.config.AppConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppConfigTest {
    private fun config(
        url: String,
        allowHttp: Boolean = false,
    ) = AppConfig(url, "test", allowHttp)

    @Test
    fun `release builds accept only https URLs with a host`() {
        assertEquals("https://api.example.test/v1", config("https://api.example.test/v1/").baseUrl)
        assertEquals("api.example.test", config("https://api.example.test/v1/").apiHost)
        listOf("", "http://api.example.test", "api.example.test", "https://").forEach {
            assertNull(it, config(it).baseUrl)
        }
    }

    @Test
    fun `debug builds also accept http to this device, but never refresh over it`() {
        listOf("http://localhost:8080", "http://127.0.0.1:8080", "HTTP://LOCALHOST").forEach {
            val local = config("$it/", allowHttp = true)
            assertEquals(it, local.baseUrl)
            assertNull(it, local.secureBaseUrl)
        }
        listOf("http://api.example.test", "http://10.0.2.2:8080", "http://localhost.evil.test").forEach {
            assertNull(it, config(it, allowHttp = true).baseUrl)
        }
        assertEquals("https://a.test", config("https://a.test", allowHttp = true).secureBaseUrl)
        assertNull(config("ftp://a.test", allowHttp = true).baseUrl)
    }

    @Test
    fun `http is accepted by default only in a debug build`() {
        assertEquals(BuildConfig.DEBUG, AppConfig("http://localhost", "test").baseUrl != null)
    }
}
