package com.example.servicejournal.domain.validation

import com.example.servicejournal.domain.model.Category

/** Поля формы, к которым может быть привязана ошибка проверки. */
enum class FormField { TITLE, DESCRIPTION, ROOM, CATEGORY }

/** Введённые пользователем значения формы заявки. */
data class TicketFormInput(
    val title: String = "",
    val description: String = "",
    val room: String = "",
    val category: Category? = null,
)

/** Результат проверки формы: карта «поле → текст ошибки». */
data class ValidationResult(val errors: Map<FormField, String> = emptyMap()) {
    val isValid: Boolean get() = errors.isEmpty()

    fun errorFor(field: FormField): String? = errors[field]

    companion object {
        val Valid = ValidationResult()
    }
}

/**
 * Базовая проверка формы на первом спринте: обязательные поля и минимальная
 * длина текста. Правила черновика и обязательной фотографии для высокого
 * приоритета появятся на третьем спринте.
 */
object TicketValidator {

    const val TITLE_MIN_LENGTH = 3
    const val DESCRIPTION_MIN_LENGTH = 5

    fun validate(input: TicketFormInput): ValidationResult {
        val errors = linkedMapOf<FormField, String>()

        when {
            input.title.isBlank() -> errors[FormField.TITLE] = "Введите название заявки"
            input.title.trim().length < TITLE_MIN_LENGTH ->
                errors[FormField.TITLE] = "Название должно быть не короче $TITLE_MIN_LENGTH символов"
        }

        when {
            input.description.isBlank() -> errors[FormField.DESCRIPTION] = "Опишите неисправность"
            input.description.trim().length < DESCRIPTION_MIN_LENGTH ->
                errors[FormField.DESCRIPTION] =
                    "Описание должно быть не короче $DESCRIPTION_MIN_LENGTH символов"
        }

        if (input.room.isBlank()) {
            errors[FormField.ROOM] = "Укажите кабинет"
        }

        if (input.category == null) {
            errors[FormField.CATEGORY] = "Укажите категорию"
        }

        return ValidationResult(errors)
    }
}
