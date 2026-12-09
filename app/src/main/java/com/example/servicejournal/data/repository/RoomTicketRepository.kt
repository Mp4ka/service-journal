package com.example.servicejournal.data.repository

import com.example.servicejournal.data.local.TicketDao
import com.example.servicejournal.domain.model.Ticket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Реализация репозитория поверх Room.
 *
 * Даты создания и обновления проставляет репозиторий, а не экран:
 * так они всегда согласованы и одинаковы во всех местах приложения.
 */
class RoomTicketRepository(
    private val dao: TicketDao,
    private val now: () -> Long = System::currentTimeMillis,
) : TicketRepository {

    override fun observeTickets(): Flow<List<Ticket>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeTicket(id: Long): Flow<Ticket?> =
        dao.observeById(id).map { entity -> entity?.toDomain() }

    override suspend fun getTicket(id: Long): Ticket? = dao.findById(id)?.toDomain()

    override suspend fun createTicket(ticket: Ticket): Long {
        val timestamp = now()
        val entity = ticket.copy(
            id = 0L,
            createdAt = if (ticket.createdAt > 0L) ticket.createdAt else timestamp,
            updatedAt = timestamp,
        ).toEntity()
        return dao.insert(entity)
    }

    override suspend fun updateTicket(ticket: Ticket) {
        val existing = dao.findById(ticket.id) ?: throw TicketNotFoundException(ticket.id)
        dao.update(
            ticket.copy(
                createdAt = existing.createdAt,
                updatedAt = now(),
            ).toEntity(),
        )
    }
}
