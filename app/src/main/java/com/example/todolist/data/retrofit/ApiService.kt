package com.example.todolist.data.retrofit

import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Users
    @GET("users")
    suspend fun getUsers(): Response<List<UserDto>>

    @POST("users")
    suspend fun createUser(@Body user: CreateUserRequest): Response<UserDto>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: String): Response<UserDto>

    @PATCH("users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body user: UpdateUserRequest): Response<UserDto>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Response<Unit>

    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    // Tasks
    @GET("tasks")
    suspend fun getTasks(): Response<List<TaskDto>>

    @POST("tasks")
    suspend fun createTask(@Body task: CreateTaskRequest): Response<TaskDto>

    @GET("tasks/{id}")
    suspend fun getTaskById(@Path("id") id: String): Response<TaskDto>

    @PATCH("tasks/{id}")
    suspend fun updateTask(@Path("id") id: String, @Body task: UpdateTaskRequest): Response<TaskDto>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String): Response<Unit>

    // Groups / Categories
    @GET("groups")
    suspend fun getGroups(): Response<List<GroupDto>>

    @POST("groups")
    suspend fun createGroup(@Body group: CreateGroupRequest): Response<GroupDto>

    @GET("groups/{id}")
    suspend fun getGroupById(@Path("id") id: String): Response<GroupDto>

    @PATCH("groups/{id}")
    suspend fun updateGroup(@Path("id") id: String, @Body group: UpdateGroupRequest): Response<GroupDto>

    @DELETE("groups/{id}")
    suspend fun deleteGroup(@Path("id") id: String): Response<Unit>
}
