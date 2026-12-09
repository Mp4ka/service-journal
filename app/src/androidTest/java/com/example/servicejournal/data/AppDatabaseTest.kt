package com.example.servicejournal.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.servicejournal.data.local.AppDatabase
import com.example.servicejournal.data.repository.RoomTicketRepository
import com.example.servicejournal.data.repository.TicketRepository
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.domain.model.TicketStatus
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Инструментальный тест Room: проверяет, что заявка действительно сохраняется
 * в файловой базе и читается обратно после переоткрытия базы — то есть
 * переживает перезапуск приложения.
 */
@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: TicketRepository
    private lateinit var databaseFile: File

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        databaseFile = context.getDatabasePath("test_service_journal.db")
        databaseFile.parentFile?.mkdirs()
        database = Room.databaseBuilder(context, AppDatabase::class.java, databaseFile.absolutePath)
            .allowMainThreadQueries()
            .build()
        repository = RoomTicketRepository(database.ticketDao())
    }

    @After
    fun tearDown() {
        database.close()
        databaseFile.delete()
    }

    private fun sample() = Ticket(
        title = "Не работает мышь",
        description = "В кабинете 105 не работает мышь на компьютере №3",
        room = "105",
        category = Category.PERIPHERAL,
        priority = Priority.NORMAL,
        status = TicketStatus.NEW,
    )

    @Test
    fun savedTicketIsReadBack() = runBlocking {
        val id = repository.createTicket(sample())

        val loaded = repository.getTicket(id)

        assertNotNull(loaded)
        assertEquals("Не работает мышь", loaded!!.title)
        assertEquals(Category.PERIPHERAL, loaded.category)
    }

    @Test
    fun ticketSurvivesDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val id = repository.createTicket(sample())
        database.close()

        val reopened = Room.databaseBuilder(context, AppDatabase::class.java, databaseFile.absolutePath)
            .allowMainThreadQueries()
            .build()
        val reloaded = RoomTicketRepository(reopened.ticketDao()).getTicket(id)
        database = reopened

        assertNotNull(reloaded)
        assertEquals("Не работает мышь", reloaded!!.title)
    }

    @Test
    fun editedTicketKeepsCreationTime() = runBlocking {
        val id = repository.createTicket(sample())
        val created = repository.getTicket(id)!!.createdAt

        repository.updateTicket(repository.getTicket(id)!!.copy(title = "Мышь заменена"))

        val stored = repository.getTicket(id)!!
        assertEquals("Мышь заменена", stored.title)
        assertEquals(created, stored.createdAt)
    }

    @Test
    fun observeTicketsReturnsSavedTickets() = runBlocking {
        repository.createTicket(sample())

        val tickets = repository.observeTickets().first()

        assertEquals(1, tickets.size)
        assertNull(repository.getTicket(999L))
    }
}
