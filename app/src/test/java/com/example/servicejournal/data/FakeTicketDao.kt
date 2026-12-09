package com.example.servicejournal.data

import com.example.servicejournal.data.local.TicketDao
import com.example.servicejournal.data.local.TicketEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory реализация DAO для JVM-тестов репозитория:
 * не требует Android и Room-кодогенерации.
 */
class FakeTicketDao : TicketDao {

    private val items = MutableStateFlow<Map<Long, TicketEntity>>(emptyMap())
    private var nextId = 1L

    override fun observeAll(): Flow<List<TicketEntity>> =
        items.map { map -> map.values.sortedByDescending { it.createdAt } }

    override fun observeById(id: Long): Flow<TicketEntity?> = items.map { map -> map[id] }

    override suspend fun findById(id: Long): TicketEntity? = items.value[id]

    override suspend fun insert(entity: TicketEntity): Long {
        val id = nextId++
        items.update { it + (id to entity.copy(id = id)) }
        return id
    }

    override suspend fun update(entity: TicketEntity) {
        items.update { map -> map + (entity.id to entity) }
    }
}
