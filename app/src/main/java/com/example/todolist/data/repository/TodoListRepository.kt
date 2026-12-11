package com.example.todolist.data.repository

import com.example.todolist.data.datastore.AppSettings
import com.example.todolist.data.datastore.SettingsDataStore
import com.example.todolist.data.retrofit.*
import com.example.todolist.data.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class TodoListRepository(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao,
    private val userDao: UserDao,
    private val settingsDataStore: SettingsDataStore,
    private val apiService: ApiService = RetrofitClient.apiService
) {
    // Current Logged In User State
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser

    // DataStore Settings Flow
    val settingsFlow: Flow<AppSettings> = settingsDataStore.settingsFlow

    suspend fun setDarkMode(enabled: Boolean) = settingsDataStore.setDarkMode(enabled)
    suspend fun setLanguage(language: String) = settingsDataStore.setLanguage(language)
    suspend fun setNotificationsEnabled(enabled: Boolean) = settingsDataStore.setNotificationsEnabled(enabled)
    suspend fun resetSettingsToDefaults() = settingsDataStore.resetToDefaults()

    // Sync remote tasks and categories with Room database
    suspend fun syncDataWithServer() {
        val currentUserId = _currentUser.value?.id ?: return

        // 1. Sync Groups / Categories from Retrofit
        try {
            val groupsResponse = apiService.getGroups()
            if (groupsResponse.isSuccessful && groupsResponse.body() != null) {
                val remoteGroups = groupsResponse.body()!!
                val categoryEntities = remoteGroups.map { g ->
                    CategoryEntity(
                        id = g.id ?: UUID.randomUUID().toString(),
                        name = g.name,
                        description = null,
                        userId = currentUserId,
                        isDeleted = false
                    )
                }
                if (categoryEntities.isNotEmpty()) {
                    categoryDao.insertCategories(categoryEntities)
                }
            }
        } catch (_: Exception) { }

        // 2. Sync Tasks from Retrofit
        try {
            val tasksResponse = apiService.getTasks()
            if (tasksResponse.isSuccessful && tasksResponse.body() != null) {
                val remoteTasks = tasksResponse.body()!!
                val taskEntities = remoteTasks.map { t ->
                    TaskEntity(
                        id = if (!t.id.isNullOrBlank()) t.id else UUID.randomUUID().toString(),
                        title = t.title,
                        description = t.description,
                        completed = t.completed,
                        dueDate = "2025-12-31",
                        categoryId = t.groupId,
                        userId = currentUserId,
                        isDeleted = false
                    )
                }
                if (taskEntities.isNotEmpty()) {
                    taskDao.insertTasks(taskEntities)
                }
            }
        } catch (_: Exception) { }
    }

    // Tasks (Room & Retrofit sync)
    fun getActiveTasks(userId: String, ascending: Boolean): Flow<List<TaskEntity>> {
        return if (ascending) taskDao.getActiveTasksAsc(userId) else taskDao.getActiveTasksDesc(userId)
    }

    fun getDeletedTasks(userId: String): Flow<List<TaskEntity>> = taskDao.getDeletedTasks(userId)

    suspend fun getTaskById(id: String): TaskEntity? = taskDao.getTaskById(id)

    suspend fun addTask(title: String, description: String, dueDate: String, categoryId: String): TaskEntity {
        val currentUserId = _currentUser.value?.id ?: ""
        val newTask = TaskEntity(
            title = title,
            description = description,
            dueDate = dueDate,
            categoryId = categoryId,
            userId = currentUserId
        )
        taskDao.insertTask(newTask)
        
        // Sync to cloud via POST /tasks
        try {
            val response = apiService.createTask(
                CreateTaskRequest(
                    title = newTask.title,
                    description = newTask.description,
                    completed = newTask.completed,
                    groupId = if (newTask.categoryId.isNotBlank()) newTask.categoryId else null,
                    assigneeIds = if (currentUserId.isNotBlank()) listOf(currentUserId) else emptyList(),
                    userId = if (currentUserId.isNotBlank()) currentUserId else "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                val dtoId = dto.id
                if (!dtoId.isNullOrBlank() && dtoId != newTask.id) {
                    taskDao.hardDeleteTask(newTask.id)
                    val syncedTask = newTask.copy(id = dtoId)
                    taskDao.insertTask(syncedTask)
                }
            }
        } catch (_: Exception) { }

        return newTask
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
        try {
            val currentUserId = _currentUser.value?.id ?: task.userId
            apiService.updateTask(
                task.id,
                UpdateTaskRequest(
                    title = task.title,
                    description = task.description,
                    completed = task.completed,
                    groupId = if (task.categoryId.isNotBlank()) task.categoryId else null,
                    assigneeIds = if (currentUserId.isNotBlank()) listOf(currentUserId) else emptyList()
                )
            )
        } catch (_: Exception) { }
    }

    suspend fun toggleTaskCompleted(task: TaskEntity) {
        val updated = task.copy(completed = !task.completed)
        updateTask(updated)
    }

    suspend fun softDeleteTask(id: String) {
        taskDao.softDeleteTask(id)
    }

    suspend fun restoreTask(id: String) {
        taskDao.restoreTask(id)
    }

    suspend fun hardDeleteTask(id: String) {
        taskDao.hardDeleteTask(id)
        try {
            apiService.deleteTask(id)
        } catch (_: Exception) { }
    }

    // Categories (Room & Retrofit sync)
    fun getActiveCategories(userId: String): Flow<List<CategoryEntity>> = categoryDao.getActiveCategories(userId)

    fun getDeletedCategories(userId: String): Flow<List<CategoryEntity>> = categoryDao.getDeletedCategories(userId)

    suspend fun addCategory(name: String, description: String?): CategoryEntity {
        val currentUserId = _currentUser.value?.id ?: ""
        val category = CategoryEntity(name = name, description = description, userId = currentUserId)
        categoryDao.insertCategory(category)
        try {
            val memberIds = if (currentUserId.isNotBlank()) listOf(currentUserId) else emptyList()
            val response = apiService.createGroup(
                CreateGroupRequest(
                    name = category.name,
                    memberIds = memberIds
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                val dtoId = dto.id
                if (!dtoId.isNullOrBlank() && dtoId != category.id) {
                    categoryDao.hardDeleteCategory(category.id)
                    val syncedCat = category.copy(id = dtoId)
                    categoryDao.insertCategory(syncedCat)
                }
            }
        } catch (_: Exception) { }
        return category
    }

    suspend fun softDeleteCategory(id: String) {
        categoryDao.softDeleteCategory(id)
    }

    suspend fun restoreCategory(id: String) {
        categoryDao.restoreCategory(id)
    }

    suspend fun hardDeleteCategory(id: String) {
        categoryDao.hardDeleteCategory(id)
        try {
            apiService.deleteGroup(id)
        } catch (_: Exception) { }
    }

    // Users / Auth
    suspend fun login(identifier: String, password: String): Result<UserEntity> {
        // 1. Check local Room database first
        val localUser = userDao.getUserByIdentifier(identifier)
        if (localUser != null) {
            if (localUser.password == password) {
                _currentUser.value = localUser
                syncDataWithServer()
                return Result.success(localUser)
            } else {
                return Result.failure(Exception("Contraseña incorrecta"))
            }
        }

        // 2. Local user not found -> Attempt server authentication
        var isServerReachable = false
        try {
            val response = apiService.login(AuthRequest(name = identifier, password = password))
            isServerReachable = true
            if (response.isSuccessful && response.body() != null) {
                val authBody = response.body()!!
                if (authBody.success && authBody.access) {
                    // Password verified correctly by backend (success: true, access: true)!
                    var user = userDao.getUserByIdentifier(identifier)
                    if (user == null) {
                        try {
                            val usersResp = apiService.getUsers()
                            if (usersResp.isSuccessful && usersResp.body() != null) {
                                val remote = usersResp.body()!!.find {
                                    it.email.equals(identifier, ignoreCase = true) || it.name.equals(identifier, ignoreCase = true)
                                }
                                if (remote != null) {
                                    user = UserEntity(
                                        id = remote.id,
                                        name = remote.name,
                                        email = remote.email,
                                        password = password,
                                        photoUrl = remote.photoUrl ?: "http://localhost"
                                    )
                                    userDao.insertUser(user)
                                }
                            }
                        } catch (_: Exception) { }
                    }

                    if (user == null) {
                        user = UserEntity(
                            name = identifier,
                            email = if (identifier.contains("@")) identifier else "$identifier@example.com",
                            password = password,
                            photoUrl = "http://localhost"
                        )
                        userDao.insertUser(user)
                    } else {
                        user = user.copy(password = password)
                        userDao.updateUser(user)
                    }

                    _currentUser.value = user
                    syncDataWithServer()
                    return Result.success(user)
                } else if (!authBody.access) {
                    return Result.failure(Exception("Contraseña incorrecta"))
                }
            }
        } catch (_: Exception) {
            isServerReachable = false
        }

        // 3. If account is not in local Room database AND server is unreachable
        if (!isServerReachable) {
            return Result.failure(Exception("Sin conexión con el servidor y la cuenta no está registrada en este dispositivo"))
        }

        return Result.failure(Exception("El usuario no se encuentra registrado"))
    }

    suspend fun registerUser(name: String, email: String, password: String): Result<UserEntity> {
        // 1. Check if email already exists locally in Room
        val existingLocalUser = userDao.getUserByEmail(email)
        if (existingLocalUser != null) {
            return Result.failure(Exception("El correo electrónico ya se encuentra registrado"))
        }

        // 2. Check if email already exists remotely on the server
        try {
            val usersResponse = apiService.getUsers()
            if (usersResponse.isSuccessful && usersResponse.body() != null) {
                val remoteExists = usersResponse.body()!!.any {
                    it.email.equals(email, ignoreCase = true)
                }
                if (remoteExists) {
                    return Result.failure(Exception("El correo electrónico ya se encuentra registrado"))
                }
            }
        } catch (_: Exception) { }

        val photoUrl = "http://localhost"
        var newUser = UserEntity(
            name = name,
            email = email,
            password = password,
            photoUrl = photoUrl
        )

        try {
            val response = apiService.createUser(
                CreateUserRequest(
                    name = name,
                    email = email,
                    password = password,
                    photoUrl = photoUrl
                )
            )
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                if (dto.id.isNotBlank()) {
                    newUser = newUser.copy(id = dto.id)
                }
            }
        } catch (_: Exception) { }

        userDao.insertUser(newUser)
        _currentUser.value = newUser
        syncDataWithServer()
        return Result.success(newUser)
    }

    suspend fun updateProfile(name: String, email: String, password: String, photoUrl: String = ""): Result<UserEntity> {
        val current = _currentUser.value ?: return Result.failure(Exception("No hay usuario autenticado"))
        val finalPhotoUrl = photoUrl.ifBlank { "http://localhost" }
        val updated = current.copy(
            name = name,
            email = email,
            password = if (password.isNotBlank()) password else current.password,
            photoUrl = finalPhotoUrl
        )
        userDao.updateUser(updated)
        _currentUser.value = updated

        try {
            apiService.updateUser(
                updated.id,
                UpdateUserRequest(
                    name = updated.name,
                    email = updated.email,
                    password = if (password.isNotBlank()) password else null,
                    photoUrl = updated.photoUrl
                )
            )
        } catch (_: Exception) { }

        return Result.success(updated)
    }

    fun logout() {
        _currentUser.value = null
    }
}
