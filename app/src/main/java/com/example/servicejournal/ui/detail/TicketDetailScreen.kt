package com.example.servicejournal.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.ui.components.EmptyState
import com.example.servicejournal.ui.components.InfoRow
import com.example.servicejournal.ui.components.PriorityBadge
import com.example.servicejournal.ui.components.StatusBadge
import com.example.servicejournal.util.formatDateTime

/**
 * Экран карточки заявки: полное описание, дата создания и текущий статус.
 * Изменение статуса и удаление появятся на третьем спринте.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketDetailScreen(
    state: TicketDetailUiState,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onEdit: (Long) -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Заявка") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    state.ticket?.let { ticket ->
                        IconButton(onClick = { onEdit(ticket.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Изменить заявку")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )

                state.isNotFound -> EmptyState(
                    icon = Icons.Filled.Search,
                    title = "Заявка не найдена",
                    message = "Вернитесь к списку заявок.",
                    actionLabel = "К списку",
                    onAction = onBack,
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                else -> state.ticket?.let { ticket ->
                    TicketContent(ticket = ticket, onEdit = { onEdit(ticket.id) })
                }
            }
        }
    }
}

@Composable
private fun TicketContent(
    ticket: Ticket,
    onEdit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = ticket.title.ifBlank { "Без названия" },
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                StatusBadge(status = ticket.status)
            }
            PriorityBadge(
                priority = ticket.priority,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoRow(label = "Кабинет:", value = ticket.room.ifBlank { "—" })
                InfoRow(label = "Категория:", value = ticket.category.label)
                InfoRow(label = "Приоритет:", value = ticket.priority.label)
                InfoRow(label = "Создана:", value = formatDateTime(ticket.createdAt))
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                InfoRow(label = "Обновлена:", value = formatDateTime(ticket.updatedAt))
            }
        }

        Text(text = "Описание", style = MaterialTheme.typography.titleMedium)
        Text(
            text = ticket.description.ifBlank { "Описание не заполнено" },
            style = MaterialTheme.typography.bodyLarge,
        )

        OutlinedButton(onClick = onEdit, modifier = Modifier.fillMaxWidth()) {
            Text("Изменить заявку")
        }
    }
}
