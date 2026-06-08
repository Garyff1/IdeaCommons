package com.ideacommons.app.navigation

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumentation test for navigation route definitions.
 */
@RunWith(AndroidJUnit4::class)
class RouteTest {

    @Test
    fun `ideaDetail builds correct route`() {
        val route = Routes.ideaDetail("test-idea-123")
        assertEquals("idea_detail/test-idea-123", route)
    }

    @Test
    fun `all top-level routes are defined`() {
        assertNotNull(Routes.WELCOME)
        assertNotNull(Routes.MAIN)
        assertNotNull(Routes.LOGIN)
        assertNotNull(Routes.REGISTER)
        assertNotNull(Routes.IDEA_LIST)
        assertNotNull(Routes.IDEA_DETAIL)
        assertNotNull(Routes.IDEA_SUBMIT)
        assertNotNull(Routes.PROFILE)
        assertNotNull(Routes.EXPORT)
    }

    @Test
    fun `bottom nav items have correct labels`() {
        assertEquals("创意广场", BottomNavItem.Ideas.label)
        assertEquals("我的", BottomNavItem.Profile.label)
    }
}
