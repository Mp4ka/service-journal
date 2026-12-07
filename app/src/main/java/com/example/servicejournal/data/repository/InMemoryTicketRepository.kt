package com.example.servicejournal.data.repository

import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.domain.model.TicketStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Временные данные первого спринта: список заявок живёт в памяти процесса.
 *
 * После перезапуска приложения список снова будет демонстрационным — это ожидаемо:
 * сохранение в Room появляется на втором спринте.
 */
class InMemoryTicketRepository(
    initialTickets: List<Ticket> = DemoTickets.create(),
    private val now: () -> Long = System::currentTimeMillis,
) : TicketRepository {

    private val tickets = MutableStateFlow(initialTickets)
    private var nextId: Long = (initialTickets.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeTickets(): Flow<List<Ticket>> =
        tickets.map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeTicket(id: Long): Flow<Ticket?> =
        tickets.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getTicket(id: Long): Ticket? =
        tickets.value.firstOrNull { it.id == id }

    override suspend fun saveTicket(ticket: Ticket): Long {
        val timestamp = now()
        val existing = tickets.value.firstOrNull { it.id == ticket.id }

        if (existing == null) {
            val id = nextId++
            val created = ticket.copy(
                id = id,
                createdAt = if (ticket.createdAt > 0L) ticket.createdAt else timestamp,
                updatedAt = timestamp,
            )
            tickets.update { list -> list + created }
            return id
        }

        val updated = ticket.copy(createdAt = existing.createdAt, updatedAt = timestamp)
        tickets.update { list -> list.map { item -> if (item.id == updated.id) updated else item } }
        return updated.id
    }
}

/** Демонстрационные заявки: показывают разные категории, приоритеты и статусы. */
object DemoTickets {

    fun create(now: Long = System.currentTimeMillis()): List<Ticket> {
        val hour = 60L * 60L * 1000L
        val day = 24L * hour
        return listOf(
            Ticket(
                id = 1L,
                title = "Не включается проектор",
                description = "Проектор в кабинете 312 не реагирует на пульт и кнопку питания. " +
                    "Индикатор на корпусе не горит.",
                room = "312",
                category = Category.PROJECTOR,
                priority = Priority.HIGH,
                status = TicketStatus.NEW,
                createdAt = now - 2 * hour,
                updatedAt = now - 2 * hour,
            ),
            Ticket(
                id = 2L,
                title = "Пропал Wi-Fi в компьютерном классе",
                description = "Три компьютера не видят учебную сеть, остальные подключаются нормально.",
                room = "210",
                category = Category.NETWORK,
                priority = Priority.NORMAL,
                status = TicketStatus.IN_PROGRESS,
                createdAt = now - 1 * day,
                updatedAt = now - 5 * hour,
            ),
            Ticket(
                id = 3L,
                title = "Сломано кресло у окна",
                description = "У третьего кресла отломана спинка, сидеть небезопасно.",
                room = "105",
                category = Category.FURNITURE,
                priority = Priority.NORMAL,
                status = TicketStatus.DRAFT,
                createdAt = now - 3 * day,
                updatedAt = now - 3 * day,
            ),
        )
    }
}
