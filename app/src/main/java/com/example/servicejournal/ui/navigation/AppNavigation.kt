package com.example.servicejournal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.servicejournal.ServiceJournalApplication
import com.example.servicejournal.di.AppContainer
import com.example.servicejournal.di.TicketDetailViewModelFactory
import com.example.servicejournal.di.TicketFormViewModelFactory
import com.example.servicejournal.di.TicketListViewModelFactory
import com.example.servicejournal.ui.detail.TicketDetailScreen
import com.example.servicejournal.ui.detail.TicketDetailViewModel
import com.example.servicejournal.ui.form.TicketFormScreen
import com.example.servicejournal.ui.form.TicketFormViewModel
import com.example.servicejournal.ui.list.TicketListScreen
import com.example.servicejournal.ui.list.TicketListViewModel

/** Маршруты приложения: список, карточка заявки и форма. */
object AppRoutes {
    const val LIST = "tickets"
    const val DETAIL = "tickets/{ticketId}"
    const val FORM = "form?ticketId={ticketId}"

    const val TICKET_ID = "ticketId"

    fun detail(ticketId: Long): String = "tickets/$ticketId"

    fun form(ticketId: Long = 0L): String = "form?ticketId=$ticketId"
}

/**
 * Навигация между тремя экранами первого спринта:
 * список → карточка заявки, список → форма создания, карточка → форма редактирования.
 */
@Composable
fun ServiceJournalApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val container: AppContainer = remember(context) {
        (context.applicationContext as ServiceJournalApplication).container
    }
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LIST,
        modifier = modifier,
    ) {
        composable(AppRoutes.LIST) {
            val viewModel: TicketListViewModel = viewModel(
                factory = remember(container) { TicketListViewModelFactory(container) },
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            TicketListScreen(
                state = state,
                onQueryChange = viewModel::onQueryChange,
                onCategoryChange = viewModel::onCategoryChange,
                onPriorityChange = viewModel::onPriorityChange,
                onStatusChange = viewModel::onStatusChange,
                onResetFilter = viewModel::onResetFilter,
                onOpenTicket = { ticketId -> navController.navigate(AppRoutes.detail(ticketId)) },
                onCreateTicket = { navController.navigate(AppRoutes.form()) },
                onRetry = viewModel::onRetry,
            )
        }

        composable(
            route = AppRoutes.DETAIL,
            arguments = listOf(navArgument(AppRoutes.TICKET_ID) { type = NavType.LongType }),
        ) { entry ->
            val ticketId = entry.arguments?.getLong(AppRoutes.TICKET_ID) ?: 0L
            val viewModel: TicketDetailViewModel = viewModel(
                key = "detail-$ticketId",
                factory = remember(container, ticketId) {
                    TicketDetailViewModelFactory(container, ticketId)
                },
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            TicketDetailScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(AppRoutes.form(id)) },
            )
        }

        composable(
            route = AppRoutes.FORM,
            arguments = listOf(
                navArgument(AppRoutes.TICKET_ID) {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
        ) { entry ->
            val ticketId = entry.arguments?.getLong(AppRoutes.TICKET_ID) ?: 0L
            val viewModel: TicketFormViewModel = viewModel(
                key = "form-$ticketId",
                factory = remember(container, ticketId) {
                    TicketFormViewModelFactory(container, ticketId)
                },
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.isSaved) {
                if (state.isSaved) {
                    viewModel.consumeSavedFlag()
                    navController.popBackStack()
                }
            }

            TicketFormScreen(
                state = state,
                onTitleChange = viewModel::onTitleChange,
                onDescriptionChange = viewModel::onDescriptionChange,
                onRoomChange = viewModel::onRoomChange,
                onCategoryChange = viewModel::onCategoryChange,
                onPriorityChange = viewModel::onPriorityChange,
                onSave = viewModel::onSave,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
