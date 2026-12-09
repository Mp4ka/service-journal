package com.example.servicejournal.data

import com.example.servicejournal.data.local.TicketDao
import com.example.servicejournal.data.local.TicketEntity
import com.example.servicejournal.data.repository.RoomTicketRepository
import com.example.servicejournal.data.repository.TicketNotFoundException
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
import org.junit.Assert.fail
import org.junit.Test

/** Проверка репозитория поверх Room: сохранение, обновление и разбор данных. */
class RoomTicketRepositoryTest {

    private val dao: TicketDao = FakeTicketDao()
    private var clock = 1_000L
    private val repository = RoomTicketRepository(dao, now = { clock })

    private fun sampleTicket() = Ticket(
        title = "  Не включается проектор  ",
        description = "  Описание неисправности  ",
        room = "  312  ",
        category = Category.PROJECTOR,
        priority = Priority.NORMAL,
        status = TicketStatus.NEW,
    )

    @Test
    fun `created ticket is stored with trimmed fields and timestamps`() = runTest {
        val id = repository.createTicket(sampleTicket())

        val stored = repository.getTicket(id)
        assertNotNull(stored)
        assertEquals("Не включается проектор", stored!!.title)
        assertEquals("312", stored.room)
        assertEquals(1_000L, stored.createdAt)
        assertEquals(1_000L, stored.updatedAt)
        assertEquals(TicketStatus.NEW, stored.status)
    }

    @Test
    fun `observeTickets returns saved tickets`() = runTest {
        repository.createTicket(sampleTicket())

        val tickets = repository.observeTickets().first()

        assertEquals(1, tickets.size)
        assertEquals(Category.PROJECTOR, tickets.single().category)
    }

    @Test
    fun `tickets are ordered by creation date descending`() = runTest {
        repository.createTicket(sampleTicket())
        clock = 2_000L
        repository.createTicket(sampleTicket().copy(title = "Вторая заявка"))

        val tickets = repository.observeTickets().first()

        assertEquals("Вторая заявка", tickets.first().title)
    }

    @Test
    fun `update keeps creation time and refreshes change time`() = runTest {
        val id = repository.createTicket(sampleTicket())
        clock = 2_000L

        repository.updateTicket(repository.getTicket(id)!!.copy(title = "Новый заголовок"))

        val stored = repository.getTicket(id)!!
        assertEquals("Новый заголовок", stored.title)
        assertEquals(1_000L, stored.createdAt)
        assertEquals(2_000L, stored.updatedAt)
    }

    @Test
    fun `update of missing ticket raises not found`() = runTest {
        try {
            repository.updateTicket(sampleTicket().copy(id = 42L))
            fail("Ожидалось исключение TicketNotFoundException")
        } catch (expected: TicketNotFoundException) {
            assertTrue(expected.message!!.contains("42"))
        }
    }

    @Test
    fun `missing ticket is not found`() = runTest {
        assertNull(repository.getTicket(999L))
        assertNull(repository.observeTicket(999L).first())
    }

    @Test
    fun `unknown enum values fall back to safe defaults`() = runTest {
        val id = dao.insert(
            TicketEntity(
                title = "Импорт",
                description = "",
                room = "1",
                category = "UNKNOWN_CATEGORY",
                priority = "UNKNOWN_PRIORITY",
                status = "UNKNOWN_STATUS",
                createdAt = 1L,
                updatedAt = 1L,
            ),
        )

        val stored = repository.getTicket(id)!!

        assertEquals(Category.OTHER, stored.category)
        assertEquals(Priority.NORMAL, stored.priority)
        assertEquals(TicketStatus.NEW, stored.status)
    }
}
