package com.syzygyhub.base.navigation

import com.syzygyhub.core.navigation.Route
import com.syzygyhub.core.navigation.Router
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the shell shows: the top route and how many routes are on the stack. */
data class Destination(
    val route: Route,
    val depth: Int,
)

/** Core's [Router] has no listeners, so this publishes every change for Compose. Navigate through it. */
class Navigator(
    private val router: Router,
    start: Route,
) {
    init {
        router.push(start)
    }

    private val mutableDestination = MutableStateFlow(Destination(start, router.stackDepth))
    val destination: StateFlow<Destination> = mutableDestination.asStateFlow()

    /** Returns `false` when a route guard refuses. */
    fun go(route: Route): Boolean = router.push(route).also { publish() }

    /** Goes back one screen. The start screen is never removed. */
    fun back() {
        if (router.stackDepth > 1) {
            router.pop()
            publish()
        }
    }

    private fun publish() {
        val route = router.currentRoute ?: return
        mutableDestination.value = Destination(route, router.stackDepth)
    }
}
