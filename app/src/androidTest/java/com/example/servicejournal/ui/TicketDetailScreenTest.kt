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
import com.example.servicejournal.ui.detail.TicketDetailScreen
import com.example.servicejournal.ui.detail.TicketDetailUiState
import com.example.servicejournal.ui.theme.ServiceJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Compose UI тест карточки заявки. */
@RunWith(AndroidJUnit4::class)
class TicketDetailScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val ticket = Ticket(
        id = 2L,
        title = "Пропал Wi-Fi",
        description = "Три компьютера не видят учебную сеть",
        room = "210",
        category = Category.NETWORK,
        priority = Priority.NORMAL,
        status = TicketStatus.IN_PROGRESS,
        createdAt = 1_700_000_000_000L,
        updatedAt = 1_700_000_000_000L,
    )

    @Test
    fun detailShowsAllStoredFields() {
        composeRule.setContent {
            ServiceJournalTheme {
                TicketDetailScreen(state = TicketDetailUiState(isLoading = false, ticket = ticket))
            }
        }

        composeRule.onNodeWithText("Пропал Wi-Fi").assertIsDisplayed()
        composeRule.onNodeWithText("каб. 210").assertDoesNotExist()
        composeRule.onNodeWithText("В работе").assertIsDisplayed()
        composeRule.onNodeWithText("Сеть").assertIsDisplayed()
        composeRule.onNodeWithText("Три компьютера не видят учебную сеть").assertIsDisplayed()
        composeRule.onNodeWithText("Кабинет:").assertIsDisplayed()
        composeRule.onNodeWithText("210").assertIsDisplayed()
    }

    @Test
    fun editButtonNavigatesToForm() {
        var editedId = 0L
        composeRule.setContent {
            ServiceJournalTheme {
                TicketDetailScreen(
                    state = TicketDetailUiState(isLoading = false, ticket = ticket),
                    onEdit = { editedId = it },
                )
            }
        }

        composeRule.onNodeWithText("Изменить заявку").performClick()

        assertEquals(2L, editedId)
    }

    @Test
    fun missingTicketShowsPlaceholder() {
        composeRule.setContent {
            ServiceJournalTheme {
                TicketDetailScreen(state = TicketDetailUiState(isLoading = false, ticket = null))
            }
        }

        composeRule.onNodeWithText("Заявка не найдена").assertIsDisplayed()
    }
}
