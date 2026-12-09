package com.example.servicejournal.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Доступ к таблице заявок. Экраны работают с DAO только через репозиторий. */
@Dao
interface TicketDao {

    @Query("SELECT * FROM tickets ORDER BY created_at DESC")
    fun observeAll(): Flow<List<TicketEntity>>

    @Query("SELECT * FROM tickets WHERE id = :id")
    fun observeById(id: Long): Flow<TicketEntity?>

    @Query("SELECT * FROM tickets WHERE id = :id")
    suspend fun findById(id: Long): TicketEntity?

    @Insert
    suspend fun insert(entity: TicketEntity): Long

    @Update
    suspend fun update(entity: TicketEntity)
}
