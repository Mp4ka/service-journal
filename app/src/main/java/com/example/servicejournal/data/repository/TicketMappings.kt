package com.example.servicejournal.data.repository

import com.example.servicejournal.data.local.TicketEntity
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.Ticket
import com.example.servicejournal.domain.model.TicketStatus

/** Преобразование сущности Room в доменную модель. */
fun TicketEntity.toDomain(): Ticket = Ticket(
    id = id,
    title = title,
    description = description,
    room = room,
    category = Category.fromStorage(category),
    priority = Priority.fromStorage(priority),
    status = TicketStatus.fromStorage(status),
    createdAt = createdAt,
    updatedAt = updatedAt,
)

/** Преобразование доменной модели в сущность Room. */
fun Ticket.toEntity(): TicketEntity = TicketEntity(
    id = id,
    title = title.trim(),
    description = description.trim(),
    room = room.trim(),
    category = category.name,
    priority = priority.name,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
