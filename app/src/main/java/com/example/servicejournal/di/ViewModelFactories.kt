package com.example.servicejournal.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.servicejournal.ui.detail.TicketDetailViewModel
import com.example.servicejournal.ui.form.TicketFormViewModel
import com.example.servicejournal.ui.list.TicketListViewModel

/**
 * Фабрики ViewModel: зависимости передаются вручную, экраны не знают,
 * откуда берётся репозиторий.
 */
class TicketListViewModelFactory(
    private val container: AppContainer,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TicketListViewModel::class.java)) {
            "Неизвестная ViewModel: ${modelClass.name}"
        }
        return TicketListViewModel(container.ticketRepository) as T
    }
}

class TicketDetailViewModelFactory(
    private val container: AppContainer,
    private val ticketId: Long,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TicketDetailViewModel::class.java)) {
            "Неизвестная ViewModel: ${modelClass.name}"
        }
        return TicketDetailViewModel(container.ticketRepository, ticketId) as T
    }
}

class TicketFormViewModelFactory(
    private val container: AppContainer,
    private val ticketId: Long,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TicketFormViewModel::class.java)) {
            "Неизвестная ViewModel: ${modelClass.name}"
        }
        return TicketFormViewModel(container.ticketRepository, ticketId) as T
    }
}
