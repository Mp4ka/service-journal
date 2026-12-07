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
 * Проверка основного результата первого спринта: приложение запускается
 * и позволяет перейти между тремя экранами, а созданная в форме заявка
 * появляется в списке.
 */
@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun listOpensTicketAndBackToJournal() {
        waitForText("Не включается проектор")

        composeRule.onNodeWithText("Не включается проектор").performClick()
        waitForText("Описание")
        composeRule.onNodeWithText("Заявка").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Назад").performClick()
        waitForText("Журнал заявок")
        composeRule.onNodeWithText("Журнал заявок").assertIsDisplayed()
    }

    @Test
    fun floatingButtonOpensEmptyForm() {
        waitForText("Не включается проектор")

        composeRule.onNodeWithText("Новая заявка", useUnmergedTree = true).performClick()
        waitForText("Обязательные поля: название, описание, категория и кабинет.")
        composeRule.onNodeWithText("Новая заявка", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun createdTicketAppearsInList() {
        waitForText("Не включается проектор")

        composeRule.onNodeWithText("Новая заявка", useUnmergedTree = true).performClick()
        waitForText("Обязательные поля: название, описание, категория и кабинет.")

        val fields = composeRule.onAllNodes(hasSetTextAction())
        fields[0].performTextInput("Не работает принтер")
        fields[1].performTextInput("401")
        fields[2].performTextInput("Принтер не печатает после заправки картриджа")

        composeRule.onNodeWithText("Выберите категорию").performClick()
        composeRule.onNodeWithText("Периферия").performClick()
        composeRule.onNodeWithText("Сохранить").performClick()

        waitForText("Не работает принтер")
        composeRule.onNodeWithText("Не работает принтер").assertIsDisplayed()
    }
}
