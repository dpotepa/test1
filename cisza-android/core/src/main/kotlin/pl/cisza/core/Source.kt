package pl.cisza.core

/** Chat apps Cisza reads from, identified by their Android package name. */
enum class Source(val label: String, val packageName: String) {
    MESSENGER("Messenger", "com.facebook.orca"),
    INSTAGRAM("Instagram", "com.instagram.android"),
    WHATSAPP("WhatsApp", "com.whatsapp"),
    TELEGRAM("Telegram", "org.telegram.messenger"),
    SIGNAL("Signal", "org.thoughtcrime.securesms");

    companion object {
        /** Return the source for a package name, or null when the app is not supported. */
        fun fromPackage(packageName: String): Source? = entries.firstOrNull { it.packageName == packageName }
    }
}
