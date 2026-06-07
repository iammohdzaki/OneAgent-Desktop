package ai.oneagent.sdui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SduiCardRenderer(card: SduiCard, modifier: Modifier = Modifier) {
    when (card) {
        is SduiCard.Checklist -> ChecklistCard(card, modifier)
        is SduiCard.FileList -> FileListCard(card, modifier)
        is SduiCard.StorageInfo -> StorageInfoCard(card, modifier)
        is SduiCard.OperationResult -> OperationResultCard(card, modifier)
        is SduiCard.PlainText -> PlainTextCard(card.text, modifier)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared card surface
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CardSurface(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        content = content
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Plain text
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PlainTextCard(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Checklist
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ChecklistCard(card: SduiCard.Checklist, modifier: Modifier = Modifier) {
    var items by remember(card) { mutableStateOf(card.items) }

    CardSurface(modifier, accentColor = Color(0xFF7C6FF7)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("☑", fontSize = 18.sp, color = Color(0xFF7C6FF7))
            Spacer(Modifier.width(8.dp))
            Text(
                card.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(10.dp))

        items.forEachIndexed { idx, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        items = items.toMutableList().also { it[idx] = it[idx].copy(checked = !it[idx].checked) }
                    }
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = item.checked,
                    onCheckedChange = { checked ->
                        items = items.toMutableList().also { it[idx] = it[idx].copy(checked = checked) }
                    },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF7C6FF7))
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    item.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        val done = items.count { it.checked }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { if (items.isEmpty()) 0f else done.toFloat() / items.size },
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
            color = Color(0xFF7C6FF7),
            trackColor = MaterialTheme.colorScheme.background
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "$done / ${items.size} done",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// File list
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun FileListCard(card: SduiCard.FileList, modifier: Modifier = Modifier) {
    CardSurface(modifier, accentColor = Color(0xFF4FC3F7)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("📁", fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                card.directory.ifBlank { "Directory" },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${card.count} items",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))

        card.entries.take(8).forEach { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (entry.isDir) "📂" else "📄", fontSize = 14.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    entry.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                if (!entry.isDir && entry.sizeBytes > 0) {
                    Text(
                        formatSize(entry.sizeBytes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (card.count > 8) {
            Spacer(Modifier.height(6.dp))
            Text(
                "+${card.count - 8} more",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "${bytes}B"
    bytes < 1_048_576 -> "${bytes / 1024}KB"
    bytes < 1_073_741_824 -> "${bytes / 1_048_576}MB"
    else -> "${bytes / 1_073_741_824}GB"
}

// ─────────────────────────────────────────────────────────────────────────────
// Storage info
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun StorageInfoCard(card: SduiCard.StorageInfo, modifier: Modifier = Modifier) {
    val usedVal = card.usedGB.toFloatOrNull() ?: 0f
    val totalVal = card.totalGB.toFloatOrNull() ?: 1f
    val fraction = (usedVal / totalVal).coerceIn(0f, 1f)

    CardSurface(modifier, accentColor = Color(0xFF66BB6A)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("💾", fontSize = 16.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                "Storage",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(12.dp))

        // Horizontal stat row
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StorageStat("Total", "${card.totalGB} GB", Color(0xFF66BB6A))
            StorageStat("Used", "${card.usedGB} GB", Color(0xFFEF5350))
            StorageStat("Free", "${card.freeGB} GB", Color(0xFF4FC3F7))
        }

        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = if (fraction > 0.85f) Color(0xFFEF5350) else Color(0xFF66BB6A),
            trackColor = MaterialTheme.colorScheme.background
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "${(fraction * 100).toInt()}% used",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StorageStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Operation result
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun OperationResultCard(card: SduiCard.OperationResult, modifier: Modifier = Modifier) {
    val accent = if (card.success) Color(0xFF66BB6A) else Color(0xFFEF5350)
    val icon = if (card.success) "✓" else "✕"

    CardSurface(modifier, accentColor = accent) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 14.sp, color = accent, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    card.message,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                card.detail?.let { detail ->
                    Text(
                        detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
