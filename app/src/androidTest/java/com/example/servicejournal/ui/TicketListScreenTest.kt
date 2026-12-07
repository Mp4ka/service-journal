package com.example.servicejournal.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.domain.model.TicketStatus
import com.example.servicejournal.ui.list.TicketListScreen
import com.example.servicejournal.ui.list.TicketListUiState
import com.example.servicejournal.ui.theme.ServiceJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Compose UI тест списка заявок: карточки, пустой список и переход к карточке. */
@RunWith(AndroidJUnit4::class)
class TicketListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val ticket = Ticket(
        id = 1L,
        title = "Не включается проектор",
        description = "Проектор не реагирует на пульт",
        room = "312",
        category = Category.PROJECTOR,
        priority = Priority.HIGH,
        status = TicketStatus.NEW,
        createdAt = 1_700_000_000_000L,
        updatedAt = 1_700_000_000_000L,
    )

    @Test
    fun cardShowsTitleRoomCategoryAndStatus() {
        composeRule.setContent {
            ServiceJournalTheme {
                TicketListScreen(
                    state = TicketListUiState(isLoading = false, tickets = listOf(ticket)),
                )
            }
        }

        composeRule.onNodeWithText("Не включается проектор").assertIsDisplayed()
        composeRule.onNodeWithText("каб. 312").assertIsDisplayed()
        composeRule.onNodeWithText("Проектор").assertIsDisplayed()
        composeRule.onNodeWithText("Новая").assertIsDisplayed()
        composeRule.onNodeWithText("Высокий").assertIsDisplayed()
    }

    @Test
    fun cardClickOpensTicket() {
        var openedId = 0L
        composeRule.setContent {
            ServiceJournalTheme {
                TicketListScreen(
                    state = TicketListUiState(isLoading = false, tickets = listOf(ticket)),
                    onOpenTicket = { openedId = it },
                )
            }
        }

        composeRule.onNodeWithText("Не включается проектор").performClick()

        assertEquals(1L, openedId)
    }

    @Test
    fun emptyListShowsPlaceholderWithCreateAction() {
        var createClicked = false
        composeRule.setContent {
            ServiceJournalTheme {
                TicketListScreen(
                    state = TicketListUiState(isLoading = false, tickets = emptyList()),
                    onCreateTicket = { createClicked = true },
                )
            }
        }

        composeRule.onNodeWithText("Пока нет заявок").assertIsDisplayed()
        composeRule.onNodeWithText("Создать заявку").performClick()
        assertTrue(createClicked)
    }
}
