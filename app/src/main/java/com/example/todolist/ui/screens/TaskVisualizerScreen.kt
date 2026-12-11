package com.example.todolist.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todolist.data.room.CategoryEntity
import com.example.todolist.data.room.TaskEntity
import com.example.todolist.data.room.UserEntity
import com.example.todolist.ui.sensor.DeviceOrientation
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskVisualizerScreen(
    tasks: List<TaskEntity>,
    categories: List<CategoryEntity>,
    currentUser: UserEntity?,
    searchQuery: String,
    isSortAscending: Boolean,
    deviceOrientation: DeviceOrientation = DeviceOrientation.PORTRAIT,
    onSearchQueryChange: (String) -> Unit,
    onToggleSortOrder: () -> Unit,
    onTaskToggleCompleted: (TaskEntity) -> Unit,
    onTaskDelete: (String) -> Unit,
    onTaskClick: (TaskEntity) -> Unit,
    onNavigateToCreateTask: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToTrash: () -> Unit,
    onLogout: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Menú Principal",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(16.dp))

                        NavigationDrawerItem(
                            label = { Text("Configuración") },
                            selected = false,
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Configuración") },
                            onClick = {
                                scope.launch { drawerState.close() }
                                onNavigateToSettings()
                            }
                        )

                        NavigationDrawerItem(
                            label = { Text("Categorías") },
                            selected = false,
                            icon = { Icon(Icons.Default.Category, contentDescription = "Categorías") },
                            onClick = {
                                scope.launch { drawerState.close() }
                                onNavigateToCategories()
                            }
                        )

                        NavigationDrawerItem(
                            label = { Text("Papelera") },
                            selected = false,
                            icon = { Icon(Icons.Default.Delete, contentDescription = "Papelera") },
                            onClick = {
                                scope.launch { drawerState.close() }
                                onNavigateToTrash()
                            }
                        )
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                        // Display user email above logout button as specified
                        Text(
                            text = currentUser?.email ?: "usuario@ejemplo.com",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                scope.launch { drawerState.close() }
                                onLogout()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cerrar sesión")
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Visualizador de tareas") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
                        }
                    },
                    actions = {
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(Icons.Default.Person, contentDescription = "Perfil")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                // Buscador
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Buscar tareas...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Actions row: Arrow sort (left) and Plus create task (right/center)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleSortOrder) {
                        Icon(
                            imageVector = if (isSortAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = "Ordenar por fecha (${if (isSortAscending) "Ascendente" else "Descendente"})"
                        )
                    }

                    IconButton(onClick = onNavigateToCreateTask) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Crear Tarea",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Dynamic tasks list adapting to Orientation (Gyroscope/Accelerometer detection)
                if (tasks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay tareas disponibles",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (deviceOrientation == DeviceOrientation.LANDSCAPE) {
                    // Landscape Mode: 2-column Grid layout adaptative to Gyroscope rotation
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tasks, key = { it.id }) { task ->
                            val categoryName = categories.find { it.id == task.categoryId }?.name
                            TaskItemCard(
                                task = task,
                                categoryName = categoryName,
                                onToggleCompleted = { onTaskToggleCompleted(task) },
                                onDelete = { onTaskDelete(task.id) },
                                onClick = { onTaskClick(task) }
                            )
                        }
                    }
                } else {
                    // Portrait Mode: 1-column Vertical List
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tasks, key = { it.id }) { task ->
                            val categoryName = categories.find { it.id == task.categoryId }?.name
                            TaskItemCard(
                                task = task,
                                categoryName = categoryName,
                                onToggleCompleted = { onTaskToggleCompleted(task) },
                                onDelete = { onTaskDelete(task.id) },
                                onClick = { onTaskClick(task) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItemCard(
    task: TaskEntity,
    categoryName: String?,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.completed,
                onCheckedChange = { onToggleCompleted() }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Fecha: ${task.dueDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    if (!categoryName.isNullOrBlank()) {
                        Text(
                            text = "• Categoría: $categoryName",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar tarea",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
