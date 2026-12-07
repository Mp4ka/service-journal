package com.example.servicejournal.domain

import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.validation.FormField
import com.example.servicejournal.domain.validation.TicketFormInput
import com.example.servicejournal.domain.validation.TicketValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Проверка правил валидации формы заявки (JVM-тесты). */
class TicketValidatorTest {

    private fun validInput() = TicketFormInput(
        title = "Не включается проектор",
        description = "Проектор в кабинете 312 не реагирует на пульт",
        room = "312",
        category = Category.PROJECTOR,
    )

    @Test
    fun `fully filled form is valid`() {
        val result = TicketValidator.validate(validInput())

        assertTrue(result.isValid)
        assertNull(result.errorFor(FormField.TITLE))
    }

    @Test
    fun `blank title is rejected`() {
        val result = TicketValidator.validate(validInput().copy(title = "   "))

        assertFalse(result.isValid)
        assertEquals("Введите название заявки", result.errorFor(FormField.TITLE))
    }

    @Test
    fun `too short title is rejected`() {
        val result = TicketValidator.validate(validInput().copy(title = "ПК"))

        assertEquals(
            "Название должно быть не короче ${TicketValidator.TITLE_MIN_LENGTH} символов",
            result.errorFor(FormField.TITLE),
        )
    }

    @Test
    fun `blank description is rejected`() {
        val result = TicketValidator.validate(validInput().copy(description = ""))

        assertNotNull(result.errorFor(FormField.DESCRIPTION))
    }

    @Test
    fun `too short description is rejected`() {
        val result = TicketValidator.validate(validInput().copy(description = "Нет"))

        assertNotNull(result.errorFor(FormField.DESCRIPTION))
    }

    @Test
    fun `blank room is rejected`() {
        val result = TicketValidator.validate(validInput().copy(room = " "))

        assertEquals("Укажите кабинет", result.errorFor(FormField.ROOM))
    }

    @Test
    fun `missing category is rejected`() {
        val result = TicketValidator.validate(validInput().copy(category = null))

        assertEquals("Укажите категорию", result.errorFor(FormField.CATEGORY))
    }

    @Test
    fun `all fields are reported at once`() {
        val result = TicketValidator.validate(TicketFormInput())

        assertEquals(
            setOf(FormField.TITLE, FormField.DESCRIPTION, FormField.ROOM, FormField.CATEGORY),
            result.errors.keys,
        )
    }
}
