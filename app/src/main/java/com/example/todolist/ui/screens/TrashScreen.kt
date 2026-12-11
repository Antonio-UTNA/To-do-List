package com.example.todolist.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todolist.data.room.CategoryEntity
import com.example.todolist.data.room.TaskEntity

enum class TrashViewType {
    TAREAS,
    CATEGORIAS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
    deletedTasks: List<TaskEntity>,
    deletedCategories: List<CategoryEntity>,
    onHardDeleteTask: (String) -> Unit,
    onRestoreTask: (String) -> Unit,
    onHardDeleteCategory: (String) -> Unit,
    onRestoreCategory: (String) -> Unit,
    onCloseClick: () -> Unit
) {
    var selectedType by remember { mutableStateOf(TrashViewType.TAREAS) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Papelera") },
                navigationIcon = {
                    IconButton(onClick = onCloseClick) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Dropdown / Combobox to choose between Tasks (default) or Categories
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = !dropdownExpanded }
            ) {
                OutlinedTextField(
                    value = if (selectedType == TrashViewType.TAREAS) "Ver Tareas eliminadas" else "Ver Categorías eliminadas",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Visualizar elementos") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Tareas") },
                        onClick = {
                            selectedType = TrashViewType.TAREAS
                            dropdownExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Categorías") },
                        onClick = {
                            selectedType = TrashViewType.CATEGORIAS
                            dropdownExpanded = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedType == TrashViewType.TAREAS) {
                if (deletedTasks.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay tareas en la papelera",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(deletedTasks, key = { it.id }) { task ->
                            DeletedTaskItemCard(
                                task = task,
                                onRestore = { onRestoreTask(task.id) },
                                onHardDelete = { onHardDeleteTask(task.id) }
                            )
                        }
                    }
                }
            } else {
                if (deletedCategories.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay categorías en la papelera",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(deletedCategories, key = { it.id }) { category ->
                            DeletedCategoryItemCard(
                                category = category,
                                onRestore = { onRestoreCategory(category.id) },
                                onHardDelete = { onHardDeleteCategory(category.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeletedTaskItemCard(
    task: TaskEntity,
    onRestore: () -> Unit,
    onHardDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Fecha límite: ${task.dueDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row {
                IconButton(onClick = onRestore) {
                    Icon(
                        imageVector = Icons.Default.Restore,
                        contentDescription = "Restaurar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onHardDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "Eliminar definitivamente",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun DeletedCategoryItemCard(
    category: CategoryEntity,
    onRestore: () -> Unit,
    onHardDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium
                )
                if (!category.description.isNullOrBlank()) {
                    Text(
                        text = category.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row {
                IconButton(onClick = onRestore) {
                    Icon(
                        imageVector = Icons.Default.Restore,
                        contentDescription = "Restaurar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onHardDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = "Eliminar definitivamente",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
