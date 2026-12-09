package com.example.servicejournal.ui.common

import com.example.servicejournal.data.repository.TicketNotFoundException
import java.io.IOException

/**
 * Переводит техническое исключение в понятный пользователю текст.
 * Используется всеми экранами, чтобы сообщения об ошибках были одинаковыми.
 */
fun Throwable.toUserMessage(): String = when (this) {
    is TicketNotFoundException ->
        "Заявка не найдена. Возможно, её удалили."

    is IOException ->
        "Не удалось прочитать данные. Проверьте свободное место и повторите попытку."

    else -> message?.takeIf { it.isNotBlank() }
        ?: "Не удалось выполнить операцию: ${this::class.simpleName ?: "неизвестная ошибка"}"
}
