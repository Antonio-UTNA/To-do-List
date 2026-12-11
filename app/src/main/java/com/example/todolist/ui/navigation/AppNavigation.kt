package com.example.todolist.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todolist.ui.MainViewModel
import com.example.todolist.ui.screens.*
import com.example.todolist.ui.sensor.DeviceOrientation
import com.example.todolist.ui.sensor.RememberSensorObserver

object Screen {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val TASK_VISUALIZER = "task_visualizer"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val CREATE_TASK = "create_task"
    const val TASK_DETAIL = "task_detail"
    const val CATEGORIES_LIST = "categories_list"
    const val CREATE_CATEGORY = "create_category"
    const val TRASH = "trash"
}

@Composable
fun AppNavigation(
    viewModel: MainViewModel,
    navController: NavHostController = rememberNavController()
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val tasks by viewModel.activeTasks.collectAsState()
    val categories by viewModel.activeCategories.collectAsState()
    val deletedTasks by viewModel.deletedTasks.collectAsState()
    val deletedCategories by viewModel.deletedCategories.collectAsState()
    val selectedTask by viewModel.selectedTask.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSortAscending by viewModel.isSortAscending.collectAsState()

    var deviceOrientation by remember { mutableStateOf(DeviceOrientation.PORTRAIT) }

    // Register Accelerometer (Shake to create task) & Gyroscope (Rotation adaptation)
    RememberSensorObserver(
        onShake = {
            if (currentUser != null && navController.currentDestination?.route != Screen.CREATE_TASK) {
                navController.navigate(Screen.CREATE_TASK)
            }
        },
        onOrientationChange = { newOrientation ->
            deviceOrientation = newOrientation
        }
    )

    // Default start destination is LOGIN, or TASK_VISUALIZER if already logged in
    val startDestination = if (currentUser != null) Screen.TASK_VISUALIZER else Screen.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.LOGIN) {
            LoginScreen(
                onLoginClick = { email, pass, onError ->
                    viewModel.login(
                        email = email,
                        pass = pass,
                        onSuccess = {
                            navController.navigate(Screen.TASK_VISUALIZER) {
                                popUpTo(Screen.LOGIN) { inclusive = true }
                            }
                        },
                        onError = onError
                    )
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.REGISTER)
                }
            )
        }

        composable(Screen.REGISTER) {
            RegisterScreen(
                onRegisterClick = { name, email, pass, onError ->
                    viewModel.register(
                        name = name,
                        email = email,
                        pass = pass,
                        onSuccess = {
                            navController.navigate(Screen.TASK_VISUALIZER) {
                                popUpTo(Screen.LOGIN) { inclusive = true }
                            }
                        },
                        onError = onError
                    )
                },
                onCancelClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.TASK_VISUALIZER) {
            TaskVisualizerScreen(
                tasks = tasks,
                categories = categories,
                currentUser = currentUser,
                searchQuery = searchQuery,
                isSortAscending = isSortAscending,
                deviceOrientation = deviceOrientation,
                onSearchQueryChange = { viewModel.searchQuery.value = it },
                onToggleSortOrder = { viewModel.toggleSortOrder() },
                onTaskToggleCompleted = { viewModel.toggleTaskCompleted(it) },
                onTaskDelete = { viewModel.softDeleteTask(it) },
                onTaskClick = { task ->
                    viewModel.selectTask(task.id)
                    navController.navigate(Screen.TASK_DETAIL)
                },
                onNavigateToCreateTask = { navController.navigate(Screen.CREATE_TASK) },
                onNavigateToProfile = { navController.navigate(Screen.PROFILE) },
                onNavigateToSettings = { navController.navigate(Screen.SETTINGS) },
                onNavigateToCategories = { navController.navigate(Screen.CATEGORIES_LIST) },
                onNavigateToTrash = { navController.navigate(Screen.TRASH) },
                onLogout = {
                    viewModel.logout {
                        navController.navigate(Screen.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.PROFILE) {
            ProfileScreen(
                currentUser = currentUser,
                onSaveProfile = { name, email, pass, photoUrl, onError ->
                    viewModel.updateProfile(name, email, pass, photoUrl, onSuccess = {}, onError = onError)
                },
                onCloseClick = { navController.popBackStack() },
                onLogoutClick = {
                    viewModel.logout {
                        navController.navigate(Screen.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.SETTINGS) {
            SettingsScreen(
                settings = settings,
                onDarkModeChange = { viewModel.setDarkMode(it) },
                onLanguageChange = { viewModel.setLanguage(it) },
                onNotificationsChange = { viewModel.setNotificationsEnabled(it) },
                onResetDefaults = { viewModel.resetSettingsToDefaults() },
                onCloseClick = { navController.popBackStack() }
            )
        }

        composable(Screen.CREATE_TASK) {
            CreateTaskScreen(
                categories = categories,
                onCreateTask = { title, desc, date, catId ->
                    viewModel.createTask(title, desc, date, catId) {
                        navController.popBackStack()
                    }
                },
                onCloseClick = { navController.popBackStack() }
            )
        }

        composable(Screen.TASK_DETAIL) {
            TaskDetailScreen(
                task = selectedTask,
                categories = categories,
                onConfirmChanges = { updatedTask ->
                    viewModel.updateTask(updatedTask) {
                        navController.popBackStack()
                    }
                },
                onCloseClick = { navController.popBackStack() }
            )
        }

        composable(Screen.CATEGORIES_LIST) {
            CategoriesListScreen(
                categories = categories,
                onDeleteCategory = { viewModel.softDeleteCategory(it) },
                onNavigateToCreateCategory = { navController.navigate(Screen.CREATE_CATEGORY) },
                onCloseClick = { navController.popBackStack() }
            )
        }

        composable(Screen.CREATE_CATEGORY) {
            CreateCategoryScreen(
                onCreateCategory = { name, desc ->
                    viewModel.createCategory(name, desc) {
                        navController.popBackStack()
                    }
                },
                onCloseClick = { navController.popBackStack() }
            )
        }

        composable(Screen.TRASH) {
            TrashScreen(
                deletedTasks = deletedTasks,
                deletedCategories = deletedCategories,
                onHardDeleteTask = { viewModel.hardDeleteTask(it) },
                onRestoreTask = { viewModel.restoreTask(it) },
                onHardDeleteCategory = { viewModel.hardDeleteCategory(it) },
                onRestoreCategory = { viewModel.restoreCategory(it) },
                onCloseClick = { navController.popBackStack() }
            )
        }
    }
}
