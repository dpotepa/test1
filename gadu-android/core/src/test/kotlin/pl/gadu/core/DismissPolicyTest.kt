package pl.gadu.core

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Checks which notifications may be removed from the status bar. */
class DismissPolicyTest {

    /** A normal message is removed when the option is on. */
    @Test
    fun messageRemovedWhenEnabled() {
        assertTrue(DismissPolicy.shouldDismiss(enabled = true, clearable = true, category = "msg"))
    }

    /** Nothing is removed when the option is off. */
    @Test
    fun nothingRemovedWhenDisabled() {
        assertFalse(DismissPolicy.shouldDismiss(enabled = false, clearable = true, category = "msg"))
    }

    /** An incoming call stays visible even with the option on. */
    @Test
    fun callIsKept() {
        assertFalse(DismissPolicy.shouldDismiss(enabled = true, clearable = true, category = DismissPolicy.CATEGORY_CALL))
    }

    /** An ongoing notification that the system marks as not clearable is kept. */
    @Test
    fun notClearableIsKept() {
        assertFalse(DismissPolicy.shouldDismiss(enabled = true, clearable = false, category = "msg"))
    }

    /** A notification without category is treated as a message. */
    @Test
    fun missingCategoryIsRemoved() {
        assertTrue(DismissPolicy.shouldDismiss(enabled = true, clearable = true, category = null))
    }
}
