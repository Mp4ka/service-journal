package com.example.servicejournal

import android.app.Application
import com.example.servicejournal.di.AppContainer

/**
 * Точка входа приложения: создаёт контейнер зависимостей,
 * который живёт столько же, сколько процесс.
 */
class ServiceJournalApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
