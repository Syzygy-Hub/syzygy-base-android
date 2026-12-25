package com.syzygyhub.base.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.syzygyhub.base.config.AppConfig
import com.syzygyhub.base.di.AppModule
import com.syzygyhub.base.features.auth.domain.AuthRepositoryProtocol
import com.syzygyhub.base.features.auth.domain.Session
import com.syzygyhub.base.features.auth.presentation.LoginScreen
import com.syzygyhub.base.features.auth.presentation.LoginViewModel
import com.syzygyhub.base.features.home.presentation.HomeScreen
import com.syzygyhub.base.features.settings.SettingsScreen
import com.syzygyhub.ui.android.components.feedback.LoadingView
import kotlinx.coroutines.launch

/** Shows the screen that matches the auth state. */
@Composable
fun AppNavigation(appModule: AppModule) {
    val dependencies by produceState<Pair<AuthRepositoryProtocol, AppConfig>?>(null, appModule) {
        value = appModule.container.resolve(AuthRepositoryProtocol::class) to
            appModule.container.resolve(AppConfig::class)
    }
    val (auth, config) = dependencies ?: return LoadingView()
    val session by auth.session.collectAsStateWithLifecycle()

    when (session) {
        Session.LOADING -> LoadingView()
        Session.SIGNED_OUT -> {
            val loginViewModel = viewModel { LoginViewModel(auth) }
            LoginScreen(loginViewModel)
        }
        Session.SIGNED_IN -> SignedInContent(auth, config)
    }
}

@Composable
private fun SignedInContent(
    auth: AuthRepositoryProtocol,
    config: AppConfig,
) {
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showSettings) {
        BackHandler { showSettings = false }
        SettingsScreen(
            config = config,
            isDemoMode = auth.isDemoMode,
            onBack = { showSettings = false },
            onLogout = { scope.launch { auth.logout() } },
        )
    } else {
        HomeScreen(onOpenSettings = { showSettings = true })
    }
}
