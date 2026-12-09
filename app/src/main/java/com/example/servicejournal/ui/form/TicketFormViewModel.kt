package com.example.servicejournal.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.servicejournal.data.repository.TicketNotFoundException
import com.example.servicejournal.data.repository.TicketRepository
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.domain.model.TicketStatus
import com.example.servicejournal.domain.validation.FormField
import com.example.servicejournal.domain.validation.TicketFormInput
import com.example.servicejournal.domain.validation.TicketValidator
import com.example.servicejournal.domain.validation.ValidationResult
import com.example.servicejournal.ui.common.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Состояние формы создания и редактирования заявки. */
data class TicketFormUiState(
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val title: String = "",
    val description: String = "",
    val room: String = "",
    val category: Category? = null,
    val priority: Priority = Priority.NORMAL,
    val validation: ValidationResult = ValidationResult.Valid,
    val showErrors: Boolean = false,
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val isSaved: Boolean = false,
) {
    val screenTitle: String get() = if (isEditing) "Редактирование заявки" else "Новая заявка"

    fun errorFor(field: FormField): String? = if (showErrors) validation.errorFor(field) else null

    fun toInput(): TicketFormInput = TicketFormInput(
        title = title,
        description = description,
        room = room,
        category = category,
    )
}

/**
 * Логика формы: загрузка заявки из базы, проверка полей и сохранение.
 * Данные сохраняются в Room через репозиторий.
 */
class TicketFormViewModel(
    private val repository: TicketRepository,
    private val ticketId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TicketFormUiState(
            isLoading = ticketId != 0L,
            isEditing = ticketId != 0L,
        ),
    )
    val uiState: StateFlow<TicketFormUiState> = _uiState.asStateFlow()

    init {
        if (ticketId != 0L) {
            loadTicket(ticketId)
        }
    }

    private fun loadTicket(id: Long) {
        viewModelScope.launch {
            runCatching { repository.getTicket(id) }
                .onSuccess { ticket ->
                    if (ticket == null) {
                        _uiState.update {
                            it.copy(isLoading = false, saveError = "Заявка не найдена")
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isEditing = true,
                                title = ticket.title,
                                description = ticket.description,
                                room = ticket.room,
                                category = ticket.category,
                                priority = ticket.priority,
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, saveError = error.toUserMessage()) }
                }
        }
    }

    fun onTitleChange(value: String) = updateInput { it.copy(title = value) }

    fun onDescriptionChange(value: String) = updateInput { it.copy(description = value) }

    fun onRoomChange(value: String) = updateInput { it.copy(room = value) }

    fun onCategoryChange(category: Category?) = updateInput { it.copy(category = category) }

    fun onPriorityChange(priority: Priority) = updateInput { it.copy(priority = priority) }

    /** Проверяет поля и сохраняет заявку в базе данных. */
    fun onSave() {
        val current = _uiState.value
        if (current.isSaving || current.isLoading) return

        val validation = TicketValidator.validate(current.toInput())
        if (!validation.isValid) {
            _uiState.update { it.copy(validation = validation, showErrors = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = null) }
            runCatching {
                if (current.isEditing) {
                    val existing = repository.getTicket(ticketId)
                        ?: throw TicketNotFoundException(ticketId)
                    repository.updateTicket(
                        existing.copy(
                            title = current.title,
                            description = current.description,
                            room = current.room,
                            category = current.category ?: Category.OTHER,
                            priority = current.priority,
                        ),
                    )
                } else {
                    repository.createTicket(
                        Ticket(
                            title = current.title,
                            description = current.description,
                            room = current.room,
                            category = current.category ?: Category.OTHER,
                            priority = current.priority,
                            status = TicketStatus.NEW,
                        ),
                    )
                }
            }
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isSaving = false, saveError = error.toUserMessage())
                    }
                }
        }
    }

    fun consumeSavedFlag() {
        _uiState.update { it.copy(isSaved = false) }
    }

    /**
     * Любое изменение ввода идёт через этот метод: если пользователь уже видел
     * ошибки проверки, они пересчитываются сразу и исчезают по мере исправления.
     */
    private fun updateInput(transform: (TicketFormUiState) -> TicketFormUiState) {
        _uiState.update { state ->
            val updated = transform(state)
            if (state.showErrors) {
                updated.copy(validation = TicketValidator.validate(updated.toInput()))
            } else {
                updated
            }
        }
    }
}
