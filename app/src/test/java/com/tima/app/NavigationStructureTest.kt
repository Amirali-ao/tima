package com.tima.app

import com.tima.app.ui.navigation.Routes
import com.tima.app.ui.navigation.TopLevel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationStructureTest {
    @Test
    fun planLineRemainsAnInternalTasksDestinationNotABottomNavigationTab() {
        assertTrue(TopLevel.entries.any { it.route == Routes.DAILY })
        assertFalse(TopLevel.entries.any { it.route == Routes.PLAN_LINE })
        assertFalse(Routes.PLAN_LINE in TopLevel.routes)
        assertFalse(TopLevel.entries.any { it.route == Routes.ALARMS })
        assertFalse(Routes.ALARMS in TopLevel.routes)
    }
}
