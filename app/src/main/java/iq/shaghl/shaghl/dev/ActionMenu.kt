package iq.shaghl.shaghl.dev

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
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

// 4ap (his pick: reaction model 2): thin navy outline icons. Reaction keys stay the old emoji strings
// (the backend stores them), only the drawing changes.
private const val THUMB_D = "M1 21h4V9H1v12zm22-11c0-1.1-.9-2-2-2h-6.31l.95-4.57.03-.32c0-.41-.17-.79-.44-1.06L14.17 1 7.59 7.59C7.22 7.95 7 8.45 7 9v10c0 1.1.9 2 2 2h9c.83 0 1.54-.5 1.84-1.22l3.02-7.05c.09-.23.14-.47.14-.73v-2z"
private const val HEART_D = "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"
private const val PRAY_D = "M11.4 2.5C8.8 4.8 6.9 8.3 6.8 12c0 1.9.4 3.5 1 5.1l3.6-.7zM12.6 2.5c2.6 2.3 4.5 5.8 4.6 9.5 0 1.9-.4 3.5-1 5.1l-3.6-.7zM7.4 18.2l4.2-.8.4 4.6-4.4.9zM16.6 18.2l-4.2-.8-.4 4.6 4.4.9z"
val ReactionKeys = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")

@Composable
fun ReactionIcon(key: String, modifier: Modifier = Modifier) {
    val tint = if (isSystemInDarkTheme()) Color.White else Color(0xFF0A2850)
    if (key !in ReactionKeys) { Text(key); return }
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val sw = Stroke(width = 1.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun pathOf(d: String, rot: Float = 0f): androidx.compose.ui.graphics.Path {
            val p = PathParser().parsePathString(d).toPath()
            val m = Matrix()
            m.scale(u, u)
            if (rot != 0f) { m.translate(12f, 12f); m.rotateZ(rot); m.translate(-12f, -12f) }
            p.transform(m)
            return p
        }
        fun c(x: Float, y: Float) = Offset(x * u, y * u)
        when (key) {
            "👍" -> drawPath(pathOf(THUMB_D), tint, style = sw)
            "❤️" -> drawPath(pathOf(HEART_D), tint, style = sw)
            "🙏" -> drawPath(pathOf(PRAY_D, 24f), tint, style = sw)
            else -> {
                drawCircle(tint, radius = 10f * u, center = c(12f, 12f), style = sw)
                when (key) {
                    "😂" -> {
                        drawArc(tint, 200f, 140f, false, c(6.8f, 8.6f), Size(3.6f * u, 3.4f * u), style = sw)
                        drawArc(tint, 200f, 140f, false, c(13.6f, 8.6f), Size(3.6f * u, 3.4f * u), style = sw)
                        drawArc(tint, 0f, 180f, true, c(7f, 11.5f), Size(10f * u, 7f * u))
                    }
                    "😮" -> {
                        drawCircle(tint, 1.1f * u, c(8.6f, 9.5f)); drawCircle(tint, 1.1f * u, c(15.4f, 9.5f))
                        drawOval(tint, c(10.6f, 13.6f), Size(2.8f * u, 4f * u), style = sw)
                    }
                    else -> {
                        drawCircle(tint, 1.1f * u, c(8.6f, 9.5f)); drawCircle(tint, 1.1f * u, c(15.4f, 9.5f))
                        drawArc(tint, 200f, 140f, false, c(8f, 14f), Size(8f * u, 6f * u), style = sw)
                    }
                }
            }
        }
    }
}
