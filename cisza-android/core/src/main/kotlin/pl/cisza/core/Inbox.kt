package pl.cisza.core

/** One conversation in the unified inbox. Same chat name in two apps gives two conversations. */
data class Conversation(
    val source: Source,
    val chat: String,
    val messages: List<Message>,
    val unread: Int,
) {
    /** Stable identifier used by the UI and to find the reply action. */
    val key: String get() = keyOf(source, chat)

    /** Most recent message, shown as the preview in the list. */
    val last: Message get() = messages.last()

    companion object {
        /** Build the conversation key from its source and chat name. */
        fun keyOf(source: Source, chat: String): String = "${source.name}:$chat"
    }
}

/** In-memory store merging messages from all sources into conversations. */
class Inbox(private val filter: ContentFilter = ContentFilter()) {
    private val conversations = mutableMapOf<String, Conversation>()

    /**
     * Filter the message text and add it to its conversation.
     * A repeated notification for the same message (same sender, text and time) is ignored.
     */
    fun add(message: Message): Conversation {
        val clean = message.copy(text = filter.clean(message.text))
        val key = Conversation.keyOf(clean.source, clean.chat)
        val current = conversations[key] ?: Conversation(clean.source, clean.chat, emptyList(), 0)
        if (clean in current.messages) return current
        val updated = current.copy(
            messages = current.messages + clean,
            unread = if (clean.outgoing) current.unread else current.unread + 1,
        )
        conversations[key] = updated
        return updated
    }

    /** All conversations, newest activity first. */
    fun conversations(): List<Conversation> = conversations.values.sortedByDescending { it.last.time }

    /** Reset the unread counter of a conversation. Unknown keys are ignored. */
    fun markRead(key: String) {
        conversations[key]?.let { conversations[key] = it.copy(unread = 0) }
    }
}
