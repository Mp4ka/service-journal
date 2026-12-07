package com.example.servicejournal.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DATE_TIME_PATTERN = "dd.MM.yyyy HH:mm"
private const val DATE_PATTERN = "dd.MM.yyyy"
private val ruLocale: Locale = Locale.forLanguageTag("ru-RU")

/** Дата и время создания/обновления заявки в локальном часовом поясе. */
fun formatDateTime(millis: Long): String =
    SimpleDateFormat(DATE_TIME_PATTERN, ruLocale).format(Date(millis))

/** Только дата — для компактных карточек списка. */
fun formatDate(millis: Long): String =
    SimpleDateFormat(DATE_PATTERN, ruLocale).format(Date(millis))
