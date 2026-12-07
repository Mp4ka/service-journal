package com.example.servicejournal.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.TicketStatus
import com.example.servicejournal.ui.theme.highPriorityColors
import com.example.servicejournal.ui.theme.statusPalette

/** Цветная плашка статуса заявки. */
@Composable
fun StatusBadge(status: TicketStatus, modifier: Modifier = Modifier) {
    val palette = statusPalette(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = palette.container,
        contentColor = palette.content,
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/** Плашка «Высокий приоритет». Для обычного приоритета ничего не рисуется. */
@Composable
fun PriorityBadge(priority: Priority, modifier: Modifier = Modifier) {
    if (priority != Priority.HIGH) return
    val palette = highPriorityColors()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = palette.container,
        contentColor = palette.content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "Высокий",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(start = 4.dp),
                maxLines = 1,
            )
        }
    }
}

/** Строка «подпись — значение» для карточки заявки. */
@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
