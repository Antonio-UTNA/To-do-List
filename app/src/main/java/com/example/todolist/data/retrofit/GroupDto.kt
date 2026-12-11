package com.example.todolist.data.retrofit

import com.google.gson.annotations.SerializedName

data class GroupDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String,
    @SerializedName("memberIds") val memberIds: List<String> = emptyList()
)
