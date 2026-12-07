package com.example.servicejournal.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.validation.TicketFormInput
import com.example.servicejournal.domain.validation.TicketValidator
import com.example.servicejournal.ui.form.TicketFormScreen
import com.example.servicejournal.ui.form.TicketFormUiState
import com.example.servicejournal.ui.theme.ServiceJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Compose UI тест формы заявки. */
@RunWith(AndroidJUnit4::class)
class TicketFormScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyFormShowsValidationErrors() {
        composeRule.setContent {
            ServiceJournalTheme {
                TicketFormScreen(
                    state = TicketFormUiState(
                        validation = TicketValidator.validate(TicketFormInput()),
                        showErrors = true,
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Введите название заявки").assertIsDisplayed()
        composeRule.onNodeWithText("Опишите неисправность").assertIsDisplayed()
        composeRule.onNodeWithText("Укажите кабинет").assertIsDisplayed()
        composeRule.onNodeWithText("Укажите категорию").assertIsDisplayed()
    }

    @Test
    fun filledFormHasNoErrors() {
        val input = TicketFormInput(
            title = "Не включается проектор",
            description = "Проектор не реагирует на пульт",
            room = "312",
            category = Category.PROJECTOR,
        )
        composeRule.setContent {
            ServiceJournalTheme {
                TicketFormScreen(
                    state = TicketFormUiState(
                        title = input.title,
                        description = input.description,
                        room = input.room,
                        category = input.category,
                        validation = TicketValidator.validate(input),
                        showErrors = true,
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Введите название заявки").assertDoesNotExist()
        composeRule.onNodeWithText("Укажите категорию").assertDoesNotExist()
    }

    @Test
    fun inputAndSaveAreForwarded() {
        var typedTitle = ""
        var saved = false
        composeRule.setContent {
            ServiceJournalTheme {
                TicketFormScreen(
                    state = TicketFormUiState(),
                    onTitleChange = { typedTitle = it },
                    onSave = { saved = true },
                )
            }
        }

        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput("Тест")
        composeRule.onNodeWithText("Сохранить").performClick()

        assertEquals("Тест", typedTitle)
        assertEquals(true, saved)
    }

    @Test
    fun categoryCanBeSelected() {
        var selected: Category? = null
        composeRule.setContent {
            ServiceJournalTheme {
                TicketFormScreen(
                    state = TicketFormUiState(),
                    onCategoryChange = { selected = it },
                )
            }
        }

        composeRule.onNodeWithText("Выберите категорию").performClick()
        composeRule.onNodeWithText("Сеть").performClick()

        assertEquals(Category.NETWORK, selected)
    }
}
