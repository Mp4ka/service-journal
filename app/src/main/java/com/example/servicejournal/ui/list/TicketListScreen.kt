package com.example.servicejournal.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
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
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.TicketStatus
import com.example.servicejournal.ui.components.EmptyState
import com.example.servicejournal.ui.components.ErrorState
import com.example.servicejournal.ui.components.LoadingState
import com.example.servicejournal.ui.components.TicketCard
import com.example.servicejournal.ui.components.TicketFilterRow
import com.example.servicejournal.ui.components.TicketSearchField

/**
 * Экран списка заявок: поиск, фильтры и состояния
 * «нет заявок», «ничего не найдено», «ошибка чтения».
 *
 * Функция не знает про ViewModel — получает состояние и вызывает колбэки,
 * поэтому её можно проверить Compose-тестом без базы данных.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketListScreen(
    state: TicketListUiState,
    modifier: Modifier = Modifier,
    onQueryChange: (String) -> Unit = {},
    onCategoryChange: (Category?) -> Unit = {},
    onPriorityChange: (Priority?) -> Unit = {},
    onStatusChange: (TicketStatus?) -> Unit = {},
    onResetFilter: () -> Unit = {},
    onOpenTicket: (Long) -> Unit = {},
    onCreateTicket: () -> Unit = {},
    onRetry: () -> Unit = {},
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TicketSearchField(
                query = state.filter.query,
                onQueryChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            TicketFilterRow(
                filter = state.filter,
                onCategoryChange = onCategoryChange,
                onPriorityChange = onPriorityChange,
                onStatusChange = onStatusChange,
                onReset = onResetFilter,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> LoadingState(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 48.dp),
                    )

                    state.errorMessage != null -> ErrorState(
                        message = state.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )

                    state.isEmptyJournal -> EmptyState(
                        icon = Icons.AutoMirrored.Filled.List,
                        title = "Пока нет заявок",
                        message = "Создайте первую заявку на обслуживание оборудования — " +
                            "она сохранится в базе устройства.",
                        actionLabel = "Создать заявку",
                        onAction = onCreateTicket,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )

                    state.isEmptyResult -> EmptyState(
                        icon = Icons.Filled.Search,
                        title = "Ничего не найдено",
                        message = "Измените запрос или сбросьте фильтры. " +
                            "Всего заявок: ${state.totalCount}.",
                        actionLabel = "Сбросить фильтры",
                        onAction = onResetFilter,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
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
}
