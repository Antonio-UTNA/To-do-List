package com.example.todolist.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.datastore.AppSettings
import com.example.todolist.data.datastore.SettingsDataStore
import com.example.todolist.data.repository.TodoListRepository
import com.example.todolist.data.room.AppDatabase
import com.example.todolist.data.room.CategoryEntity
import com.example.todolist.data.room.TaskEntity
import com.example.todolist.data.room.UserEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val settingsDataStore = SettingsDataStore(application)
    val repository = TodoListRepository(
        taskDao = db.taskDao(),
        categoryDao = db.categoryDao(),
        userDao = db.userDao(),
        settingsDataStore = settingsDataStore
    )

    // User & Session
    val currentUser: StateFlow<UserEntity?> = repository.currentUser

    init {
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) {
                    repository.syncDataWithServer()
                }
            }
        }
    }

    // Settings
    val settings: StateFlow<AppSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings()
    )

    // Task Search & Sort State
    val searchQuery = MutableStateFlow("")
    val isSortAscending = MutableStateFlow(true)

    // Active Tasks Flow with User Isolation, Filtering & Sorting
    val activeTasks: StateFlow<List<TaskEntity>> = combine(
        currentUser,
        isSortAscending,
        searchQuery
    ) { user, ascending, query ->
        Triple(user?.id ?: "", ascending, query)
    }.flatMapLatest { (userId, ascending, query) ->
        repository.getActiveTasks(userId, ascending).map { tasks ->
            if (query.isBlank()) {
                tasks
            } else {
                tasks.filter {
                    it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Categories with User Isolation
    val activeCategories: StateFlow<List<CategoryEntity>> = currentUser.flatMapLatest { user ->
        repository.getActiveCategories(user?.id ?: "")
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Deleted Tasks and Categories (Trash) with User Isolation
    val deletedTasks: StateFlow<List<TaskEntity>> = currentUser.flatMapLatest { user ->
        repository.getDeletedTasks(user?.id ?: "")
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val deletedCategories: StateFlow<List<CategoryEntity>> = currentUser.flatMapLatest { user ->
        repository.getDeletedCategories(user?.id ?: "")
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Selected Task Detail
    private val _selectedTask = MutableStateFlow<TaskEntity?>(null)
    val selectedTask: StateFlow<TaskEntity?> = _selectedTask

    fun selectTask(taskId: String) {
        viewModelScope.launch {
            _selectedTask.value = repository.getTaskById(taskId)
        }
    }

    // Actions
    fun toggleSortOrder() {
        isSortAscending.value = !isSortAscending.value
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task)
        }
    }

    fun createTask(title: String, description: String, dueDate: String, categoryId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.addTask(title, description, dueDate, categoryId)
            onComplete()
        }
    }

    fun updateTask(task: TaskEntity, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateTask(task)
            _selectedTask.value = task
            onComplete()
        }
    }

    fun softDeleteTask(id: String) {
        viewModelScope.launch {
            repository.softDeleteTask(id)
        }
    }

    fun restoreTask(id: String) {
        viewModelScope.launch {
            repository.restoreTask(id)
        }
    }

    fun hardDeleteTask(id: String) {
        viewModelScope.launch {
            repository.hardDeleteTask(id)
        }
    }

    fun createCategory(name: String, description: String?, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.addCategory(name, description)
            onComplete()
        }
    }

    fun softDeleteCategory(id: String) {
        viewModelScope.launch {
            repository.softDeleteCategory(id)
        }
    }

    fun restoreCategory(id: String) {
        viewModelScope.launch {
            repository.restoreCategory(id)
        }
    }

    fun hardDeleteCategory(id: String) {
        viewModelScope.launch {
            repository.hardDeleteCategory(id)
        }
    }

    // Auth Actions
    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.login(email, pass)
            result.onSuccess { onSuccess() }.onFailure { onError(it.message ?: "Error al iniciar sesión") }
        }
    }

    fun register(name: String, email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.registerUser(name, email, pass)
            result.onSuccess { onSuccess() }.onFailure { onError(it.message ?: "Error al registrar") }
        }
    }

    fun updateProfile(name: String, email: String, pass: String, photoUrl: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.updateProfile(name, email, pass, photoUrl)
            result.onSuccess { onSuccess() }.onFailure { onError(it.message ?: "Error al actualizar perfil") }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        repository.logout()
        onLoggedOut()
    }

    // Settings Actions
    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun resetSettingsToDefaults() {
        viewModelScope.launch { repository.resetSettingsToDefaults() }
    }
}
