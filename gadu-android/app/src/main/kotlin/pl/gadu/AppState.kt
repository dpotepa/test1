package pl.gadu

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import pl.gadu.core.Conversation
import pl.gadu.core.Inbox
import pl.gadu.core.Message

/**
 * Process-wide state shared by the notification listener and the UI.
 * Both run on the main thread, so no extra locking is needed.
 */
object AppState {
    private val inbox = Inbox()
    private val replyActions = mutableMapOf<String, Notification.Action>()

    private const val PREFS = "gadu"
    private const val KEY_DISMISS = "dismiss_from_tray"

    /** Current conversations, observed by Compose. */
    var conversations by mutableStateOf(emptyList<Conversation>())
        private set

    /** Add an incoming message and remember the reply action of its notification. */
    fun receive(message: Message, replyAction: Notification.Action?) {
        val conversation = inbox.add(message)
        if (replyAction != null) replyActions[conversation.key] = replyAction
        conversations = inbox.conversations()
    }

    /** Whether read chat notifications are removed from the status bar. Off by default. */
    fun isDismissEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_DISMISS, false)

    /** Save the status bar option. */
    fun setDismissEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_DISMISS, enabled).apply()
    }

    /** Reset the unread counter of a conversation. */
    fun markRead(key: String) {
        inbox.markRead(key)
        conversations = inbox.conversations()
    }

    /**
     * Send a reply through the original app using its notification reply action.
     * Returns false when no reply action is known or the app has cancelled it.
     */
    fun reply(context: Context, conversation: Conversation, text: String): Boolean {
        val action = replyActions[conversation.key] ?: return false
        val inputs = action.remoteInputs ?: return false
        val results = Bundle().apply { inputs.forEach { putCharSequence(it.resultKey, text) } }
        val intent = Intent()
        RemoteInput.addResultsToIntent(inputs, intent, results)
        try {
            action.actionIntent.send(context, 0, intent)
        } catch (e: PendingIntent.CanceledException) {
            replyActions.remove(conversation.key)
            return false
        }
        val own = Message(conversation.source, conversation.chat, "Ja", text, System.currentTimeMillis(), outgoing = true)
        receive(own, null)
        return true
    }
}
