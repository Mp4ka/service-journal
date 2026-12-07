package com.example.servicejournal.data

import com.example.servicejournal.data.repository.DemoTickets
import com.example.servicejournal.data.repository.InMemoryTicketRepository
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.domain.model.TicketStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Проверка временного репозитория первого спринта. */
class InMemoryTicketRepositoryTest {

    private var clock = 1_000L
    private val repository = InMemoryTicketRepository(now = { clock })

    private fun newTicket() = Ticket(
        title = "  Не работает принтер  ",
        description = "  Принтер не печатает  ",
        room = "401",
        category = Category.PERIPHERAL,
        priority = Priority.NORMAL,
        status = TicketStatus.NEW,
    )

    @Test
    fun `demo tickets are available at start`() = runTest {
        val tickets = repository.observeTickets().first()

        assertEquals(3, tickets.size)
        assertTrue(tickets.all { it.title.isNotBlank() })
    }

    @Test
    fun `tickets are sorted by creation date descending`() = runTest {
        val tickets = repository.observeTickets().first()

        assertEquals(tickets.sortedByDescending { it.createdAt }, tickets)
    }

    @Test
    fun `new ticket gets identifier and timestamps`() = runTest {
        val id = repository.saveTicket(newTicket())

        val stored = repository.getTicket(id)
        assertNotNull(stored)
        assertEquals(4L, id)
        assertEquals(clock, stored!!.createdAt)
        assertEquals(clock, stored.updatedAt)
        assertEquals(4, repository.observeTickets().first().size)
    }

    @Test
    fun `existing ticket is updated and keeps creation time`() = runTest {
        val existing = repository.getTicket(1L)!!
        clock = 2_000L

        repository.saveTicket(existing.copy(title = "Новое название"))

        val stored = repository.getTicket(existing.id)!!
        assertEquals("Новое название", stored.title)
        assertEquals(existing.createdAt, stored.createdAt)
        assertEquals(2_000L, stored.updatedAt)
    }

    @Test
    fun `missing ticket is not found`() = runTest {
        assertNull(repository.getTicket(999L))
        assertNull(repository.observeTicket(999L).first())
    }

    @Test
    fun `observeTicket emits the ticket`() = runTest {
        val existing = DemoTickets.create(now = 500L).first()

        val observed = repository.observeTicket(existing.id).first()

        assertEquals(existing.title, observed?.title)
        assertEquals(existing.category, observed?.category)
    }
}
