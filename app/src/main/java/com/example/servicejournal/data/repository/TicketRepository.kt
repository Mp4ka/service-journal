package com.example.servicejournal.data.repository

import com.example.servicejournal.domain.model.Ticket
import kotlinx.coroutines.flow.Flow

/**
 * Источник данных заявок для слоя представления.
 *
 * На первом спринте данные временные и хранятся в памяти, поэтому интерфейс
 * намеренно простой. На втором спринте его реализует репозиторий поверх Room —
 * экраны и ViewModel при этом менять не придётся.
 */
interface TicketRepository {

    /** Все заявки в порядке «сначала новые». */
    fun observeTickets(): Flow<List<Ticket>>

    /** Наблюдение за одной заявкой; null — заявка не найдена. */
    fun observeTicket(id: Long): Flow<Ticket?>

    suspend fun getTicket(id: Long): Ticket?

    /** Создаёт заявку (id = 0) или обновляет существующую. Возвращает id. */
    suspend fun saveTicket(ticket: Ticket): Long
}
