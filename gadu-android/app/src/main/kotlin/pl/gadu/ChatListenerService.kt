package pl.gadu

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import pl.gadu.core.DismissPolicy
import pl.gadu.core.Message
import pl.gadu.core.Source

/** Reads chat notifications from supported apps and passes them to the shared inbox. */
class ChatListenerService : NotificationListenerService() {

    /**
     * Turn a posted notification into a message and, when the option is on, remove it from the status bar.
     * Group summaries and notifications that cannot be read are left untouched, so nothing is lost.
     */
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
        if (DismissPolicy.shouldDismiss(AppState.isDismissEnabled(this), sbn.isClearable, notification.category)) {
            cancelNotification(sbn.key)
        }
    }
}
