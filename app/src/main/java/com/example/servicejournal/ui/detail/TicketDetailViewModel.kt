package com.example.servicejournal.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicejournal.data.repository.TicketRepository
import com.example.servicejournal.domain.model.Ticket
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Состояние экрана карточки заявки. */
data class TicketDetailUiState(
    val isLoading: Boolean = true,
    val ticket: Ticket? = null,
) {
    val isNotFound: Boolean get() = !isLoading && ticket == null
}

/** Карточка заявки: на первом спринте только просмотр и переход к редактированию. */
class TicketDetailViewModel(
    repository: TicketRepository,
    private val ticketId: Long,
) : ViewModel() {

    val uiState: StateFlow<TicketDetailUiState> = repository.observeTicket(ticketId)
        .map { ticket -> TicketDetailUiState(isLoading = false, ticket = ticket) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TicketDetailUiState(),
        )
}
