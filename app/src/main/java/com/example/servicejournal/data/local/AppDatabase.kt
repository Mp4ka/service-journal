package com.example.servicejournal.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Локальная база приложения.
 *
 * exportSchema включён: схема версии 1 сохраняется в app/schemas и понадобится,
 * когда на четвёртой неделе изменится модель данных (MigrationTestHelper).
 */
@Database(
    entities = [TicketEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun ticketDao(): TicketDao

    companion object {
        const val DATABASE_NAME = "service_journal.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME,
            ).build()
    }
}
