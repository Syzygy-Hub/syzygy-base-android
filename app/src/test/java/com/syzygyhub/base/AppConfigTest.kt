package com.syzygyhub.base

import com.syzygyhub.base.config.AppConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppConfigTest {
    @Test
    fun `only https URLs with a host are accepted`() {
        assertEquals("https://api.example.test/v1", AppConfig("https://api.example.test/v1/", "dev").baseUrl)
        assertEquals("api.example.test", AppConfig("https://api.example.test/v1/", "dev").apiHost)
        listOf("", "http://api.example.test", "api.example.test", "https://").forEach {
            assertNull(it, AppConfig(it, "dev").baseUrl)
        }
    }
}
