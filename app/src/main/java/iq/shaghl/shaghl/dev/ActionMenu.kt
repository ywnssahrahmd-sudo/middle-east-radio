package iq.shaghl.shaghl.dev

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** 4ap (Younis, notes 7+8): every three-dots menu opens the chat long-press look:
 *  white card over the dimmed background. Items keep their own actions and permissions. */
class ActionMenuItem(val label: String, val danger: Boolean = false, val onClick: () -> Unit)

@Composable
fun ActionMenuDialog(items: List<ActionMenuItem>, onDismiss: () -> Unit) {
    if (items.isEmpty()) return
    Dialog(onDismissRequest = onDismiss) { ActionMenuCard(items, onDismiss) }
}

@Composable
fun ActionMenuCard(items: List<ActionMenuItem>, onDismiss: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 6.dp, modifier = Modifier.width(220.dp)) {
        Column {
            items.forEachIndexed { i, it ->
                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Text(
                    it.label,
                    color = if (it.danger) MaterialTheme.colorScheme.error else Color.Unspecified,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.fillMaxWidth().clickable { onDismiss(); it.onClick() }.padding(horizontal = 18.dp, vertical = 14.dp),
                )
            }
        }
    }
}

// 4aq (his picks): REAL emoji images (Google/Noto-style PNGs, Apache 2.0) bundled in res/drawable-nodpi so they
// look identical on every phone. The check is the real check emoji recolored to blue. Reaction keys stay the
// emoji strings (the backend stores them as plain text); old reactions keep their own bundled image.
val ReactionKeys = listOf("✅", "👍", "😂", "😢", "🔥", "💯", "👏", "❤️")
val ProfessionEmojis = listOf(
    "👨\u200d⚕\ufe0f", "👩\u200d⚕\ufe0f", "👷", "🧑\u200d🔧", "🧑\u200d🏫", "🧑\u200d🍳",
    "🧑\u200d💻", "🧑\u200d💼", "🧑\u200d🌾", "🧑\u200d🏭", "🧑\u200d🚒", "👮",
    "🧑\u200d✈\ufe0f", "🧑\u200d🎨", "🧑\u200d🔬", "🧑\u200d⚖\ufe0f", "💂", "🚚",
    "🚗", "🛵", "🛒", "📦", "🧹", "💇",
)

private fun emojiResName(key: String): String =
    "e_" + key.codePoints().toArray().joinToString("_") { Integer.toHexString(it) }

@Composable
fun EmojiImage(key: String, modifier: Modifier = Modifier) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val id = remember(key) { ctx.resources.getIdentifier(emojiResName(key), "drawable", ctx.packageName) }
    if (id != 0) androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(id), contentDescription = null, modifier = modifier)
    else Text(key)
}

@Composable
fun ReactionIcon(key: String, modifier: Modifier = Modifier) = EmojiImage(key, modifier)

/** The "+" in the chat box: bottom sheet of real profession emojis; a tap inserts it into the message box. */
@Composable
fun ProfessionSheet(onPick: (String) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().clickable(indication = null, interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }) { onDismiss() }, contentAlignment = androidx.compose.ui.Alignment.BottomCenter) {
            Surface(shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 16.dp)) {
                    Text("المهن", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    ProfessionEmojis.chunked(6).forEach { row ->
                        androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth()) {
                            row.forEach { e ->
                                Box(Modifier.weight(1f).padding(vertical = 6.dp).clickable { onPick(e); onDismiss() }, contentAlignment = androidx.compose.ui.Alignment.Center) {
                                    EmojiImage(e, Modifier.size(34.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
