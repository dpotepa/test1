package pl.cisza.core

import kotlin.test.Test
import kotlin.test.assertEquals

/** Checks grouping, unread counting, duplicates and ordering in the unified inbox. */
class InboxTest {

    /** Build a message with defaults that individual tests override. */
    private fun msg(
        text: String = "hej",
        time: Long = 1,
        source: Source = Source.WHATSAPP,
        chat: String = "Ania",
        outgoing: Boolean = false,
    ) = Message(source, chat, if (outgoing) "Ja" else chat, text, time, outgoing)

    /** Messages of one chat land in one conversation and count as unread. */
    @Test
    fun messagesOfOneChatAreGrouped() {
        val inbox = Inbox()
        inbox.add(msg("hej", 1))
        val conversation = inbox.add(msg("jesteś?", 2))
        assertEquals(1, inbox.conversations().size)
        assertEquals(listOf("hej", "jesteś?"), conversation.messages.map { it.text })
        assertEquals(2, conversation.unread)
    }

    /** The same name in two apps gives two conversations, so a reply goes back to the right app. */
    @Test
    fun sameNameInTwoAppsIsSeparate() {
        val inbox = Inbox()
        inbox.add(msg(source = Source.WHATSAPP))
        inbox.add(msg(source = Source.MESSENGER))
        assertEquals(2, inbox.conversations().size)
    }

    /** A notification posted again for the same message is not added twice. */
    @Test
    fun repeatedNotificationIsIgnored() {
        val inbox = Inbox()
        inbox.add(msg("hej", 1))
        val conversation = inbox.add(msg("hej", 1))
        assertEquals(1, conversation.messages.size)
        assertEquals(1, conversation.unread)
    }

    /** The same text sent again later is a new message, not a duplicate. */
    @Test
    fun sameTextAtOtherTimeIsKept() {
        val inbox = Inbox()
        inbox.add(msg("ok", 1))
        assertEquals(2, inbox.add(msg("ok", 2)).messages.size)
    }

    /** Own messages do not raise the unread counter. */
    @Test
    fun outgoingMessageIsNotUnread() {
        val inbox = Inbox()
        assertEquals(0, inbox.add(msg(outgoing = true)).unread)
    }

    /** markRead resets the counter of one conversation only. */
    @Test
    fun markReadResetsOneConversation() {
        val inbox = Inbox()
        inbox.add(msg(chat = "Ania"))
        inbox.add(msg(chat = "Tomek"))
        inbox.markRead(Conversation.keyOf(Source.WHATSAPP, "Ania"))
        val unread = inbox.conversations().associate { it.chat to it.unread }
        assertEquals(mapOf("Ania" to 0, "Tomek" to 1), unread)
    }

    /** The list is ordered by the latest message, newest first. */
    @Test
    fun newestConversationFirst() {
        val inbox = Inbox()
        inbox.add(msg(chat = "Ania", time = 10))
        inbox.add(msg(chat = "Tomek", time = 20))
        inbox.add(msg(chat = "Ania", time = 30))
        assertEquals(listOf("Ania", "Tomek"), inbox.conversations().map { it.chat })
    }

    /** Text is filtered before it is stored. */
    @Test
    fun textIsFilteredOnAdd() {
        val conversation = Inbox().add(msg("https://instagram.com/reel/abc"))
        assertEquals(ContentFilter.REEL_PLACEHOLDER, conversation.last.text)
    }
}
