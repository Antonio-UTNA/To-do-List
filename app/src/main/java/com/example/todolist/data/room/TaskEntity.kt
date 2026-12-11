package com.example.todolist.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val completed: Boolean = false,
    val dueDate: String, // e.g. "2025-05-20"
    val categoryId: String = "",
    val userId: String = "",
    val isDeleted: Boolean = false
)
