package com.example.servicejournal.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicejournal.data.repository.TicketRepository
import com.example.servicejournal.domain.model.Ticket
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Состояние экрана списка заявок. */
data class TicketListUiState(
    val isLoading: Boolean = true,
    val tickets: List<Ticket> = emptyList(),
) {
    /** В журнале нет ни одной заявки. */
    val isEmpty: Boolean get() = !isLoading && tickets.isEmpty()
}

/**
 * Список заявок: на первом спринте данные приходят из репозитория в памяти,
 * поэтому поиск и фильтры появятся на втором спринте вместе с Room.
 */
class TicketListViewModel(
    repository: TicketRepository,
) : ViewModel() {

    val uiState: StateFlow<TicketListUiState> = repository.observeTickets()
        .map { tickets -> TicketListUiState(isLoading = false, tickets = tickets) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TicketListUiState(),
        )
}
