package com.example.servicejournal.domain

import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.domain.model.TicketFilter
import com.example.servicejournal.domain.model.TicketStatus
import com.example.servicejournal.domain.model.filterTickets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Проверка поиска и фильтров списка заявок. */
class TicketFilterTest {

    private val projector = Ticket(
        id = 1,
        title = "Не включается проектор",
        room = "312",
        category = Category.PROJECTOR,
        priority = Priority.HIGH,
        status = TicketStatus.NEW,
        createdAt = 300,
    )
    private val network = Ticket(
        id = 2,
        title = "Пропал Wi-Fi",
        room = "210",
        category = Category.NETWORK,
        priority = Priority.NORMAL,
        status = TicketStatus.IN_PROGRESS,
        createdAt = 100,
    )
    private val chair = Ticket(
        id = 3,
        title = "Сломано кресло",
        room = "312",
        category = Category.FURNITURE,
        priority = Priority.NORMAL,
        status = TicketStatus.DONE,
        createdAt = 200,
    )

    private val tickets = listOf(projector, network, chair)

    @Test
    fun `empty filter matches every ticket`() {
        assertEquals(3, tickets.filterTickets(TicketFilter()).size)
        assertFalse(TicketFilter().isActive)
    }

    @Test
    fun `search matches title case insensitively`() {
        assertEquals(listOf(network), tickets.filterTickets(TicketFilter(query = "пропал")))
    }

    @Test
    fun `search matches room`() {
        assertEquals(listOf(projector, chair), tickets.filterTickets(TicketFilter(query = "31")))
    }

    @Test
    fun `search trims spaces`() {
        assertEquals(listOf(network), tickets.filterTickets(TicketFilter(query = "  210  ")))
    }

    @Test
    fun `search without matches returns empty list`() {
        assertTrue(tickets.filterTickets(TicketFilter(query = "принтер")).isEmpty())
    }

    @Test
    fun `category filter is applied`() {
        assertEquals(
            listOf(projector),
            tickets.filterTickets(TicketFilter(category = Category.PROJECTOR)),
        )
    }

    @Test
    fun `priority filter is applied`() {
        assertEquals(
            listOf(projector),
            tickets.filterTickets(TicketFilter(priority = Priority.HIGH)),
        )
    }

    @Test
    fun `status filter is applied`() {
        assertEquals(
            listOf(chair),
            tickets.filterTickets(TicketFilter(status = TicketStatus.DONE)),
        )
    }

    @Test
    fun `filters combine with search`() {
        val result = tickets.filterTickets(
            TicketFilter(query = "312", category = Category.FURNITURE),
        )

        assertEquals(listOf(chair), result)
        assertTrue(TicketFilter(query = "312", category = Category.FURNITURE).isActive)
    }
}
