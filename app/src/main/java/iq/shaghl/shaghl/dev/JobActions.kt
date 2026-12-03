package iq.shaghl.shaghl.dev

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import iq.shaghl.shaghl.dev.data.Job
import kotlinx.coroutines.launch

/** Three-dot menu on a job card. Poster: edit, delete, copy link. Everyone else: report, copy link. */
@Composable
internal fun JobActionsMenu(
    job: Job,
    strings: DemoStrings,
    viewerId: String,
    viewModel: ContentViewModel,
    token: suspend () -> String?,
    refreshToken: suspend () -> String?,
    onEdit: (Job) -> Unit,
    onDeleted: () -> Unit = {},
) {
    val isOwn = job.postedBy != null && job.postedBy == viewerId
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var open by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var reporting by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    Box {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).clickable { open = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.MoreVert,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            if (isOwn) {
                DropdownMenuItem(text = { Text(strings.editJob) }, onClick = { open = false; onEdit(job) })
                DropdownMenuItem(
                    text = { Text(strings.deleteJob, color = MaterialTheme.colorScheme.error) },
                    onClick = { open = false; confirmDelete = true },
                )
            } else {
                DropdownMenuItem(text = { Text(strings.reportJob) }, onClick = { open = false; reporting = true })
            }
            DropdownMenuItem(
                text = { Text(strings.copyLink) },
                onClick = {
                    open = false
                    clipboard.setText(AnnotatedString(JobLink.url(job.id)))
                    Toast.makeText(ctx, strings.linkCopied, Toast.LENGTH_SHORT).show()
                },
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            text = { Text(strings.deleteJobConfirm) },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        val r = viewModel.deleteJob(token, refreshToken, job.id)
                        busy = false
                        confirmDelete = false
                        if (r.isSuccess) onDeleted()
                        if (r.isFailure) {
                            Toast.makeText(ctx, describeError(r.exceptionOrNull() as? Exception ?: Exception("delete")), Toast.LENGTH_LONG).show()
                        }
                    }
                }) { Text(strings.deleteJob, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(strings.jobCancel) } },
        )
    }
    if (reporting) {
        AlertDialog(
            onDismissRequest = { reporting = false },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(2000) },
                    placeholder = { Text(strings.reportReasonHint) },
                    minLines = 3,
                )
            },
            confirmButton = {
                TextButton(enabled = !busy && reason.isNotBlank(), onClick = {
                    busy = true
                    scope.launch {
                        val r = viewModel.reportJob(token, refreshToken, viewerId, job.id, reason)
                        busy = false
                        reporting = false
                        val msg = if (r.isSuccess) strings.reportSent
                            else describeError(r.exceptionOrNull() as? Exception ?: Exception("report"))
                        if (r.isSuccess) reason = ""
                        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
                    }
                }) { Text(strings.reportJob) }
            },
            dismissButton = { TextButton(onClick = { reporting = false }) { Text(strings.jobCancel) } },
        )
    }
}
