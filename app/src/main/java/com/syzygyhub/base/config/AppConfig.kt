package com.syzygyhub.base.config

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
) {
    /** The base URL without a trailing slash, or `null` unless it is an `https` URL with a host. */
    val baseUrl: String? = apiBaseUrl.trim().trimEnd('/').takeIf { hostOf(it) != null }

    /** Host of [baseUrl]: the only host that receives the access token. */
    val apiHost: String? = baseUrl?.let(::hostOf)

    private fun hostOf(url: String): String? =
        runCatching { URI(url) }
            .getOrNull()
            ?.takeIf { it.scheme.equals("https", ignoreCase = true) }
            ?.host
}
