package pl.gadu.core

/** Decides whether a chat notification is removed from the status bar after Gadu has read it. */
object DismissPolicy {
    /** Category Android uses for incoming calls (Notification.CATEGORY_CALL). */
    const val CATEGORY_CALL = "call"

    /**
     * Remove only when the option is on, the system allows clearing it and it is not a call,
     * so incoming calls and ongoing notifications always stay visible.
     */
    fun shouldDismiss(enabled: Boolean, clearable: Boolean, category: String?): Boolean =
        enabled && clearable && category != CATEGORY_CALL
}
