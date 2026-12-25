package com.syzygyhub.base.features.auth.domain

import kotlinx.coroutines.flow.StateFlow

/** The one auth state that drives navigation. */
enum class Session {
    /** The stored session has not been read yet. */
    LOADING,
    SIGNED_OUT,
    SIGNED_IN,
}

/** Why a login did not succeed. */
enum class LoginError {
    NOT_CONFIGURED,
    WRONG_CREDENTIALS,
    OFFLINE,
    SERVER,
}

/** Domain-layer contract for authentication. Presentation talks to this interface only. */
interface AuthRepositoryProtocol {
    val session: StateFlow<Session>

    /** `true` when the debug-only demo backend is in use. */
    val isDemoMode: Boolean

    /** Returns `null` on success. */
    suspend fun login(
        email: String,
        password: String,
    ): LoginError?

    /** Always signs out locally, then tells the server on a best-effort basis. */
    suspend fun logout()
}
