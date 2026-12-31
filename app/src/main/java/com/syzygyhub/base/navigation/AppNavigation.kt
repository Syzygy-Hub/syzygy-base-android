package com.syzygyhub.base.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.syzygyhub.base.di.AppModule
import com.syzygyhub.base.features.start.presentation.StartScreen

/** The navigation shell: shows the screen of the current route and handles the back button. */
@Composable
fun AppNavigation(appModule: AppModule) {
    val navigator by produceState<Navigator?>(null, appModule) {
        value = appModule.container.resolve(Navigator::class)
    }
    // Until the navigator is resolved, only the window background shows.
    navigator?.let { Shell(it) }
}

@Composable
private fun Shell(navigator: Navigator) {
    val destination by navigator.destination.collectAsStateWithLifecycle()
    BackHandler(enabled = destination.depth > 1) { navigator.back() }

    when (destination.route.path) {
        Routes.START.path -> StartScreen()
    }
}
