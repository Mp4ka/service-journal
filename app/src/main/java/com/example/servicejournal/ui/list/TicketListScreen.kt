package com.example.servicejournal.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.servicejournal.ui.components.EmptyState
import com.example.servicejournal.ui.components.LoadingState
import com.example.servicejournal.ui.components.TicketCard

/**
 * Экран списка заявок.
 *
 * Функция не знает про ViewModel: получает состояние и вызывает колбэки.
 * Благодаря этому экран проверяется Compose-тестом без данных.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketListScreen(
    state: TicketListUiState,
    modifier: Modifier = Modifier,
    onOpenTicket: (Long) -> Unit = {},
    onCreateTicket: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Журнал заявок") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateTicket,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Новая заявка") },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading -> LoadingState(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 48.dp),
                )

                state.isEmpty -> EmptyState(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "Пока нет заявок",
                    message = "Создайте первую заявку на обслуживание оборудования.",
                    actionLabel = "Создать заявку",
                    onAction = onCreateTicket,
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = state.tickets, key = { ticket -> ticket.id }) { ticket ->
                        TicketCard(ticket = ticket, onClick = { onOpenTicket(ticket.id) })
                    }
                }
            }
        }
    }
}
