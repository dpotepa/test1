package pl.cisza.core

/**
 * One chat message reduced to plain text.
 *
 * @property chat conversation name (group name, or the contact for one-to-one chats)
 * @property time message time in epoch milliseconds, also used to detect duplicates
 * @property outgoing true for messages sent by the user from Cisza
 */
data class Message(
    val source: Source,
    val chat: String,
    val sender: String,
    val text: String,
    val time: Long,
    val outgoing: Boolean = false,
)
