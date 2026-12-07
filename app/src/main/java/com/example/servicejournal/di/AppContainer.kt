package com.example.servicejournal.di

import com.example.servicejournal.data.repository.InMemoryTicketRepository
import com.example.servicejournal.data.repository.TicketRepository

/**
 * Ручная сборка зависимостей приложения (без DI-библиотеки — по требованиям
 * обязательная DI-библиотека не задана). Один экземпляр на процесс.
 *
 * На первом спринте репозиторий хранит временные данные в памяти.
 */
class AppContainer {

    val ticketRepository: TicketRepository = InMemoryTicketRepository()
}
