package com.syzygyhub.base.config

import com.syzygyhub.base.BuildConfig
import com.syzygyhub.core.configuration.ConfigKey
import java.net.URI

/** The API base URL in Core's `ConfigRegistry`; empty when none is set. */
val API_BASE_URL = ConfigKey("api.base_url", "")

/**
 * Per-environment settings. [apiBaseUrl] comes from `gradle.properties`
 * (`app.apiBaseUrl.dev` for debug, `app.apiBaseUrl.prod` for release) and is empty by default.
 */
data class AppConfig(
    val apiBaseUrl: String,
    val environment: String,
    /** Debug builds also accept a plain `http` server address; release builds never do. */
    val allowHttp: Boolean = BuildConfig.DEBUG,
) {
    /**
     * The base URL without a trailing slash, or `null` unless it is an `https` URL with a host
     * (or `http`, when [allowHttp] is set). The access token is only ever attached over `https`.
     */
    val baseUrl: String? = apiBaseUrl.trim().trimEnd('/').takeIf { hostOf(it) != null }

    /** Host of [baseUrl]: the only host that receives the access token. */
    val apiHost: String? = baseUrl?.let(::hostOf)

    /** [baseUrl] when it is `https`: the only address a refresh token is sent to. */
    val secureBaseUrl: String? = baseUrl?.takeIf { isHttps(URI(it).scheme) }

    private fun isHttps(scheme: String?): Boolean = scheme.equals("https", ignoreCase = true)

    private fun hostOf(url: String): String? =
        runCatching { URI(url) }
            .getOrNull()
            ?.takeIf { isHttps(it.scheme) || (allowHttp && it.scheme.equals("http", ignoreCase = true)) }
            ?.host
}
