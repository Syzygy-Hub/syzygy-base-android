package com.syzygyhub.base.features.auth

import com.syzygyhub.base.features.auth.domain.AuthRepositoryProtocol
import com.syzygyhub.base.features.auth.domain.LoginError
import com.syzygyhub.base.features.auth.domain.Session
import com.syzygyhub.base.features.auth.presentation.LoginViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private class FakeAuth : AuthRepositoryProtocol {
        var result: LoginError? = null
        var email = ""
        override val session = MutableStateFlow(Session.SIGNED_OUT)
        override val isDemoMode = false

        override suspend fun login(
            email: String,
            password: String,
        ): LoginError? {
            this.email = email
            return result
        }

        override suspend fun logout() = Unit
    }

    private val auth = FakeAuth()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun submit(): LoginViewModel =
        LoginViewModel(auth).apply {
            onEmailChanged(" a@b.co ")
            onPasswordChanged("secret")
            onLoginClicked()
        }

    @Test
    fun `failure is shown and the input is kept`() {
        auth.result = LoginError.OFFLINE
        val state = submit().uiState.value
        assertEquals(LoginError.OFFLINE, state.error)
        assertEquals("secret", state.password)
        assertEquals("a@b.co", auth.email)
    }

    @Test
    fun `success clears the password`() {
        assertEquals("", submit().uiState.value.password)
    }
}
