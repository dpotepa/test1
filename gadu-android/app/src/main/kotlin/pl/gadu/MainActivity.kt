package pl.gadu

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import pl.gadu.core.Conversation

/** Single activity hosting the inbox and conversation screens. */
class MainActivity : ComponentActivity() {
    private var hasAccess by mutableStateOf(false)

    /** Set up the Compose content. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { GaduApp(hasAccess) } }
    }

    /** Re-check notification access each time the user comes back, e.g. from system settings. */
    override fun onResume() {
        super.onResume()
        hasAccess = packageName in NotificationManagerCompat.getEnabledListenerPackages(this)
    }
}

/** Show the inbox, or the open conversation when one is selected. */
@Composable
fun GaduApp(hasAccess: Boolean) {
    var openKey by rememberSaveable { mutableStateOf<String?>(null) }
    val open = AppState.conversations.firstOrNull { it.key == openKey }
    if (open == null) {
        InboxScreen(hasAccess) { key ->
            openKey = key
            AppState.markRead(key)
        }
    } else {
        BackHandler { openKey = null }
        ChatScreen(open)
    }
}

/** Text-only list of all conversations, newest first. */
@Composable
fun InboxScreen(hasAccess: Boolean, onOpen: (String) -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp)) {
        Text("Wiadomości", style = MaterialTheme.typography.headlineMedium)
        DismissOption()
        if (!hasAccess) {
            Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) {
                Text("Włącz dostęp do powiadomień")
            }
        }
        LazyColumn {
            items(AppState.conversations, key = { it.key }) { c ->
                Column(Modifier.fillMaxWidth().clickable { onOpen(c.key) }.padding(vertical = 12.dp)) {
                    Text(c.chat, fontWeight = if (c.unread > 0) FontWeight.SemiBold else FontWeight.Normal)
                    Text(c.last.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val unread = if (c.unread > 0) ", nowe: ${c.unread}" else ""
                    Text(c.source.label + unread, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** One conversation as plain text lines with a reply field sending through the original app. */
@Composable
fun ChatScreen(conversation: Conversation) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp)) {
        Text(conversation.chat, style = MaterialTheme.typography.headlineSmall)
        Text("przez ${conversation.source.label}", style = MaterialTheme.typography.labelSmall)
        LazyColumn(Modifier.weight(1f)) {
            items(conversation.messages) { m ->
                Text("${m.sender}: ${m.text}", Modifier.padding(vertical = 6.dp))
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Row {
            OutlinedTextField(draft, { draft = it }, Modifier.weight(1f), placeholder = { Text("Napisz wiadomość") })
            Button(
                onClick = {
                    if (AppState.reply(context, conversation, draft.trim())) {
                        draft = ""
                        error = null
                    } else {
                        error = "Nie można odpowiedzieć stąd. Otwórz ${conversation.source.label}."
                    }
                },
                enabled = draft.isNotBlank(),
            ) { Text("Wyślij") }
        }
    }
}

/** Switch for removing read chat notifications from the status bar, saved between launches. */
@Composable
fun DismissOption() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(AppState.isDismissEnabled(context)) }
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Usuwaj wiadomości z paska powiadomień", Modifier.weight(1f))
        Switch(
            checked = enabled,
            onCheckedChange = {
                enabled = it
                AppState.setDismissEnabled(context, it)
            },
        )
    }
}
