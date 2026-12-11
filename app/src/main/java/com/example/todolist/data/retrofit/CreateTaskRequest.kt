package com.example.todolist.data.retrofit

import com.google.gson.annotations.SerializedName

data class CreateTaskRequest(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("completed") val completed: Boolean = false,
    @SerializedName("groupId") val groupId: String? = null,
    @SerializedName("assigneeIds") val assigneeIds: List<String> = emptyList(),
    @SerializedName("userId") val userId: String
)
