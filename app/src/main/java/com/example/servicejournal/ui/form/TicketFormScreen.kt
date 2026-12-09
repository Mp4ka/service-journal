package com.example.servicejournal.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.validation.FormField

/**
 * Форма создания и редактирования заявки.
 *
 * Проверка полей выполняется во ViewModel через TicketValidator,
 * экран только показывает готовые сообщения и передаёт ввод наверх.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketFormScreen(
    state: TicketFormUiState,
    modifier: Modifier = Modifier,
    onTitleChange: (String) -> Unit = {},
    onDescriptionChange: (String) -> Unit = {},
    onRoomChange: (String) -> Unit = {},
    onCategoryChange: (Category?) -> Unit = {},
    onPriorityChange: (Priority) -> Unit = {},
    onSave: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(state.screenTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (state.saveError != null) {
                        Text(
                            text = state.saveError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            enabled = !state.isSaving,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Отмена")
                        }
                        Button(
                            onClick = onSave,
                            enabled = !state.isSaving,
                            modifier = Modifier.weight(1f),
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text("Сохранить")
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Обязательные поля: название, описание, категория и кабинет.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Название") },
                placeholder = { Text("Например: не включается проектор") },
                singleLine = true,
                isError = state.errorFor(FormField.TITLE) != null,
                supportingText = {
                    state.errorFor(FormField.TITLE)?.let { message ->
                        Text(text = message, color = MaterialTheme.colorScheme.error)
                    }
                },
            )

            OutlinedTextField(
                value = state.room,
                onValueChange = onRoomChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Кабинет") },
                placeholder = { Text("Например: 312") },
                singleLine = true,
                isError = state.errorFor(FormField.ROOM) != null,
                supportingText = {
                    state.errorFor(FormField.ROOM)?.let { message ->
                        Text(text = message, color = MaterialTheme.colorScheme.error)
                    }
                },
            )

            OutlinedTextField(
                value = state.description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Описание неисправности") },
                minLines = 3,
                isError = state.errorFor(FormField.DESCRIPTION) != null,
                supportingText = {
                    state.errorFor(FormField.DESCRIPTION)?.let { message ->
                        Text(text = message, color = MaterialTheme.colorScheme.error)
                    }
                },
            )

            CategorySelector(
                selected = state.category,
                isError = state.errorFor(FormField.CATEGORY) != null,
                errorMessage = state.errorFor(FormField.CATEGORY),
                onCategoryChange = onCategoryChange,
            )

            Column {
                Text(text = "Приоритет", style = MaterialTheme.typography.labelLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Priority.entries.forEach { priority ->
                        FilterChip(
                            selected = state.priority == priority,
                            onClick = { onPriorityChange(priority) },
                            label = { Text(priority.label) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategorySelector(
    selected: Category?,
    isError: Boolean,
    errorMessage: String?,
    onCategoryChange: (Category?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = selected?.label ?: "Выберите категорию",
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                Category.entries.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.label) },
                        onClick = {
                            expanded = false
                            onCategoryChange(category)
                        },
                    )
                }
            }
        }
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
            )
        }
    }
}
