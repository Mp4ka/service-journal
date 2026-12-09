package com.example.servicejournal.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.servicejournal.domain.model.Category
import com.example.servicejournal.domain.model.Priority
import com.example.servicejournal.domain.model.TicketFilter
import com.example.servicejournal.domain.model.TicketStatus

/** Поле поиска по названию и кабинету. */
@Composable
fun TicketSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text("Поиск по названию или кабинету") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Очистить поиск")
                }
            }
        },
    )
}

/** Строка фильтров: категория, приоритет, статус и сброс. */
@Composable
fun TicketFilterRow(
    filter: TicketFilter,
    onCategoryChange: (Category?) -> Unit,
    onPriorityChange: (Priority?) -> Unit,
    onStatusChange: (TicketStatus?) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterDropdown(
                label = "Категория",
                selected = filter.category,
                allLabel = "Все категории",
                options = Category.entries,
                optionLabel = { it.label },
                onSelect = onCategoryChange,
            )
            FilterDropdown(
                label = "Приоритет",
                selected = filter.priority,
                allLabel = "Любой приоритет",
                options = Priority.entries,
                optionLabel = { it.label },
                onSelect = onPriorityChange,
            )
            FilterDropdown(
                label = "Статус",
                selected = filter.status,
                allLabel = "Все статусы",
                options = TicketStatus.entries,
                optionLabel = { it.label },
                onSelect = onStatusChange,
            )
        }
        if (filter.isActive) {
            TextButton(onClick = onReset, modifier = Modifier.padding(top = 2.dp)) {
                Text("Сбросить")
            }
        }
    }
}

/** Выпадающий фильтр; первый пункт сбрасывает выбор («все значения»). */
@Composable
private fun <T> FilterDropdown(
    label: String,
    selected: T?,
    allLabel: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = selected?.let(optionLabel) ?: label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.widthIn(max = 160.dp),
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(allLabel) },
                onClick = {
                    expanded = false
                    onSelect(null)
                },
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}
