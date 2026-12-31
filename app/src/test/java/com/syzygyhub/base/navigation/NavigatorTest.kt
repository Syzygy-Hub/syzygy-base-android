package com.syzygyhub.base.navigation

import com.syzygyhub.core.navigation.Router
import com.syzygyhub.core.navigation.SimpleRoute
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigatorTest {
    private val navigator = Navigator(Router(), Routes.START)

    @Test
    fun `go and back publish the top route`() {
        val details = SimpleRoute("details")
        navigator.go(details)
        assertEquals(Destination(details, 2), navigator.destination.value)

        navigator.back()
        assertEquals(Destination(Routes.START, 1), navigator.destination.value)
    }

    @Test
    fun `back never removes the start screen`() {
        navigator.back()
        assertEquals(Destination(Routes.START, 1), navigator.destination.value)
    }
}
