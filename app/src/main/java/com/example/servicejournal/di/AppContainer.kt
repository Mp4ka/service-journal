package com.example.servicejournal.di

import android.content.Context
import com.example.servicejournal.data.local.AppDatabase
import com.example.servicejournal.data.repository.RoomTicketRepository
import com.example.servicejournal.data.repository.TicketRepository

/**
 * Ручная сборка зависимостей приложения (без DI-библиотеки — по требованиям
 * обязательная DI-библиотека не задана). Один экземпляр на процесс.
 *
 * Начиная со второго спринта данные хранятся в Room.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: AppDatabase = AppDatabase.build(appContext)

    val ticketRepository: TicketRepository = RoomTicketRepository(database.ticketDao())
}
