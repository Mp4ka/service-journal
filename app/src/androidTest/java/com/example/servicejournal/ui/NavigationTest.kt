package com.example.servicejournal.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.servicejournal.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Проверка работы приложения на реальной базе Room: создание заявки через форму,
 * переход в карточку и возврат к списку. Заголовок заявки уникален для каждого
 * запуска, поэтому тест не зависит от данных, оставшихся с прошлых прогонов.
 */
@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** Ждём, пока список заявок снова окажется на экране после сохранения. */
    private fun waitForList() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Журнал заявок").fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun createTicket(title: String): String {
        composeRule.onNodeWithText("Новая заявка", useUnmergedTree = true).performClick()
        waitForText("Обязательные поля: название, описание, категория и кабинет.")

        val fields = composeRule.onAllNodes(hasSetTextAction())
        fields[0].performTextInput(title)
        fields[1].performTextInput("401")
        fields[2].performTextInput("Принтер не печатает после заправки картриджа")

        composeRule.onNodeWithText("Выберите категорию").performClick()
        composeRule.onNodeWithText("Периферия").performClick()
        composeRule.onNodeWithText("Сохранить").performClick()

        waitForList()
        waitForText(title)
        return title
    }

    @Test
    fun createdTicketAppearsInList() {
        waitForText("Журнал заявок")
        val title = "Тестовая заявка ${System.currentTimeMillis()}"

        createTicket(title)

        composeRule.onNodeWithText(title).assertExists()
    }

    @Test
    fun openTicketAndBackToJournal() {
        waitForText("Журнал заявок")
        val title = "Заявка для карточки ${System.currentTimeMillis()}"
        createTicket(title)

        composeRule.onNodeWithText(title).performClick()
        waitForText("Заявка")
        composeRule.onNodeWithText("Описание").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Назад").performClick()
        waitForText("Журнал заявок")
        composeRule.onNodeWithText("Журнал заявок").assertIsDisplayed()
    }

    @Test
    fun newTicketFormOpens() {
        waitForText("Журнал заявок")

        composeRule.onNodeWithText("Новая заявка", useUnmergedTree = true).performClick()

        waitForText("Обязательные поля: название, описание, категория и кабинет.")
        composeRule.onNodeWithText("Новая заявка", useUnmergedTree = true).assertIsDisplayed()
    }
}
