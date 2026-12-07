package com.example.servicejournal.domain.model

/**
 * Заявка на обслуживание оборудования.
 *
 * Доменная модель не знает ни про Room, ни про Compose.
 * Фотография и правила смены статуса появятся на следующих спринтах.
 */
data class Ticket(
    val id: Long = 0L,
    val title: String = "",
    val description: String = "",
    val room: String = "",
    val category: Category = Category.OTHER,
    val priority: Priority = Priority.NORMAL,
    val status: TicketStatus = TicketStatus.NEW,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)
