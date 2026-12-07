package pl.cisza

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import pl.cisza.core.Message
import pl.cisza.core.Source

/** Reads chat notifications from supported apps and passes them to the shared inbox. */
class ChatListenerService : NotificationListenerService() {

    /** Turn a posted notification into a message; group summaries and other apps are skipped. */
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val source = Source.fromPackage(sbn.packageName) ?: return
        val notification = sbn.notification
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val extras = notification.extras
        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        val chat = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString() ?: sender
        val replyAction = notification.actions?.firstOrNull { !it.remoteInputs.isNullOrEmpty() }
        AppState.receive(Message(source, chat, sender, text, notification.`when`), replyAction)
    }
}
