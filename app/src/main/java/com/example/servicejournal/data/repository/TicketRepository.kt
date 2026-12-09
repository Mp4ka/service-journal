package com.example.servicejournal.data.repository

import com.example.servicejournal.domain.model.Ticket
import kotlinx.coroutines.flow.Flow

/**
 * Единственная точка доступа к данным заявок для слоя представления.
 * Реализация скрывает Room и детали хранения.
 */
interface TicketRepository {

    /** Все заявки в порядке «сначала новые». */
    fun observeTickets(): Flow<List<Ticket>>

    /** Наблюдение за одной заявкой; null — заявка не найдена. */
    fun observeTicket(id: Long): Flow<Ticket?>

    suspend fun getTicket(id: Long): Ticket?

    /** Создаёт заявку и возвращает её идентификатор. */
    suspend fun createTicket(ticket: Ticket): Long

    /** Сохраняет изменения существующей заявки. */
    suspend fun updateTicket(ticket: Ticket)
}

/** Заявка не найдена: запись могли удалить или она ещё не создана. */
class TicketNotFoundException(id: Long) :
    IllegalStateException("Заявка с идентификатором $id не найдена")
