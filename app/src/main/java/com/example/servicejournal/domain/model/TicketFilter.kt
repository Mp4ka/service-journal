package com.example.servicejournal.domain.model

/**
 * Состояние фильтров списка заявок: поиск по названию и кабинету,
 * фильтры по категории, приоритету и статусу.
 *
 * null в фильтре означает «любое значение».
 */
data class TicketFilter(
    val query: String = "",
    val category: Category? = null,
    val priority: Priority? = null,
    val status: TicketStatus? = null,
) {
    val isActive: Boolean
        get() = query.isNotBlank() || category != null || priority != null || status != null

    fun matches(ticket: Ticket): Boolean {
        val normalizedQuery = query.trim()
        val queryMatches = normalizedQuery.isEmpty() ||
            ticket.title.contains(normalizedQuery, ignoreCase = true) ||
            ticket.room.contains(normalizedQuery, ignoreCase = true)

        return queryMatches &&
            (category == null || ticket.category == category) &&
            (priority == null || ticket.priority == priority) &&
            (status == null || ticket.status == status)
    }
}

/** Применяет фильтр к списку заявок, сохраняя исходный порядок. */
fun List<Ticket>.filterTickets(filter: TicketFilter): List<Ticket> = filter(filter::matches)
