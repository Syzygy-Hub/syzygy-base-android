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
    fun `debug builds also accept http, but never refresh over it`() {
        val local = config("http://10.0.2.2:8080/", allowHttp = true)

        assertEquals("http://10.0.2.2:8080", local.baseUrl)
        assertNull(local.secureBaseUrl)
        assertEquals("https://a.test", config("https://a.test", allowHttp = true).secureBaseUrl)
        assertNull(config("ftp://a.test", allowHttp = true).baseUrl)
    }

    @Test
    fun `http is accepted by default only in a debug build`() {
        assertEquals(BuildConfig.DEBUG, AppConfig("http://a.test", "test").baseUrl != null)
    }
}
