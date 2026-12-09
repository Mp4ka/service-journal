package com.example.servicejournal.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicejournal.data.repository.TicketRepository
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.domain.model.TicketFilter
import com.example.servicejournal.domain.model.TicketStatus
import com.example.servicejournal.domain.model.filterTickets
import com.example.servicejournal.ui.common.toUserMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * Состояние экрана списка заявок.
 *
 * Хранит и общее количество заявок, и отфильтрованный список: так экран
 * отличает пустой журнал от «ничего не найдено по поиску».
 */
data class TicketListUiState(
    val isLoading: Boolean = true,
    val tickets: List<Ticket> = emptyList(),
    val totalCount: Int = 0,
    val filter: TicketFilter = TicketFilter(),
    val errorMessage: String? = null,
) {
    val isFilterActive: Boolean get() = filter.isActive

    /** В журнале нет ни одной заявки. */
    val isEmptyJournal: Boolean
        get() = !isLoading && errorMessage == null && totalCount == 0

    /** Заявки есть, но ни одна не подходит под поиск и фильтры. */
    val isEmptyResult: Boolean
        get() = !isLoading && errorMessage == null && totalCount > 0 && tickets.isEmpty()
}

/**
 * Список заявок: Room отдаёт Flow, ViewModel добавляет фильтры
 * и состояния загрузки/ошибки.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TicketListViewModel(
    private val repository: TicketRepository,
) : ViewModel() {

    private val filter = MutableStateFlow(TicketFilter())
    private val reloadKey = MutableStateFlow(0)

    /**
     * Данные из Room как Result: поток базы может завершиться ошибкой,
     * и экран должен показать состояние ошибки, а не упасть.
     * reloadKey позволяет повторить подписку по кнопке «Повторить».
     */
    private val ticketsResult: Flow<Result<List<Ticket>>> = reloadKey.flatMapLatest {
        repository.observeTickets()
            .map<List<Ticket>, Result<List<Ticket>>> { tickets -> Result.success(tickets) }
            .catch { throwable -> emit(Result.failure(throwable)) }
    }

    val uiState: StateFlow<TicketListUiState> = combine(ticketsResult, filter) { result, currentFilter ->
        result.fold(
            onSuccess = { all ->
                TicketListUiState(
                    isLoading = false,
                    tickets = all.filterTickets(currentFilter),
                    totalCount = all.size,
                    filter = currentFilter,
                )
            },
            onFailure = { error ->
                TicketListUiState(
                    isLoading = false,
                    filter = currentFilter,
                    errorMessage = error.toUserMessage(),
                )
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TicketListUiState(),
    )

    fun onQueryChange(value: String) {
        filter.update { it.copy(query = value) }
    }

    fun onCategoryChange(category: Category?) {
        filter.update { it.copy(category = category) }
    }

    fun onPriorityChange(priority: Priority?) {
        filter.update { it.copy(priority = priority) }
    }

    fun onStatusChange(status: TicketStatus?) {
        filter.update { it.copy(status = status) }
    }

    fun onResetFilter() {
        filter.value = TicketFilter()
    }

    fun onRetry() {
        reloadKey.update { it + 1 }
    }
}
