package com.younis.hakam.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun BoxCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Brand.Surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Brand.Stroke),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun SectionTitle(text: String, trailing: @Composable (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            color = Brand.Gold,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

@Composable
fun Field(
    label: String,
    value: String,
    onValue: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboard: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    singleLine: Boolean = true,
    placeholder: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Brand.Green,
            unfocusedBorderColor = Brand.Stroke,
            focusedLabelColor = Brand.Green,
            unfocusedLabelColor = Brand.Muted,
            cursorColor = Brand.Green,
        ),
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    busy: Boolean = false,
    color: Color = Brand.Green,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !busy,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black),
    ) {
        if (busy) {
            CircularProgressIndicator(Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
        } else {
            Text(text, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled, modifier = modifier) {
        Text(text, color = Brand.Muted)
    }
}

@Composable
fun Chip(text: String, color: Color = Brand.Gold, onClick: (() -> Unit)? = null) {
    val mod = Modifier
        .background(color.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
        .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp)
    if (onClick != null) {
        Box(mod.clickable { onClick() }) { Text(text, color = color, style = MaterialTheme.typography.labelSmall) }
    } else {
        Box(mod) { Text(text, color = color, style = MaterialTheme.typography.labelSmall) }
    }
}

@Composable
fun KeyValue(label: String, value: String, accent: Color = Brand.Text) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(label, color = Brand.Muted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(120.dp))
        Text(value, color = accent, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

@Composable
fun ErrorLine(msg: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(Brand.Error.copy(alpha = 0.10f), RoundedCornerShape(10.dp))
            .border(1.dp, Brand.Error.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp),
    ) {
        Text(msg, color = Brand.Error, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun EmptyLine(text: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Brand.Muted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun LoadingBox() {
    Box(Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Brand.Green, strokeWidth = 2.dp, modifier = Modifier.size(26.dp))
    }
}

@Composable
fun FullScreenLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Brand.Green)
    }
}

@Composable
fun Sheet(
    title: String,
    onDismiss: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean = true,
    busy: Boolean = false,
    error: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Brand.Gold, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (error != null) ErrorLine(error)
                content()
            }
        },
        confirmButton = { PrimaryButton(confirmText, onConfirm, enabled = confirmEnabled, busy = busy) },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء", color = Brand.Muted) } },
        containerColor = Brand.Surface2,
    )
}

@Composable
fun StatTile(label: String, value: String, accent: Color = Brand.Gold, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(Brand.Surface2, RoundedCornerShape(14.dp))
            .border(1.dp, Brand.Stroke, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = accent)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Brand.Muted)
    }
}

@Composable
fun ChipsRow(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (key, label) ->
            Chip(label, if (key == selected) Brand.Green else Brand.Muted) { onSelect(key) }
        }
    }
}

@Composable
fun Divider() {
    HorizontalDivider(color = Brand.Stroke, thickness = 1.dp, modifier = Modifier.padding(vertical = 6.dp))
}

@Composable
fun RowScope.Spacer8() = Box(Modifier.width(8.dp).height(1.dp))
