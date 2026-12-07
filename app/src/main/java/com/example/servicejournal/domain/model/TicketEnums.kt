package com.example.servicejournal.domain.model

/**
 * Категории неисправностей. Хранятся в базе как имя константы, чтобы данные
 * не зависели от порядка объявления и не ломались при добавлении новых значений.
 */
enum class Category(val label: String) {
    COMPUTER("Компьютер"),
    NETWORK("Сеть"),
    PROJECTOR("Проектор"),
    PERIPHERAL("Периферия"),
    FURNITURE("Мебель"),
    OTHER("Другое"),
    ;

    companion object {
        fun fromStorage(value: String?): Category =
            entries.firstOrNull { it.name == value } ?: OTHER
    }
}

/** Приоритет заявки. Для высокого приоритета фотография обязательна. */
enum class Priority(val label: String) {
    NORMAL("Обычный"),
    HIGH("Высокий"),
    ;

    companion object {
        fun fromStorage(value: String?): Priority =
            entries.firstOrNull { it.name == value } ?: NORMAL
    }
}

/** Статусы заявки и их русские подписи. */
enum class TicketStatus(val label: String) {
    DRAFT("Черновик"),
    NEW("Новая"),
    IN_PROGRESS("В работе"),
    DONE("Выполнена"),
    ;

    val isDraft: Boolean get() = this == DRAFT

    companion object {
        fun fromStorage(value: String?): TicketStatus =
            entries.firstOrNull { it.name == value } ?: DRAFT
    }
}
