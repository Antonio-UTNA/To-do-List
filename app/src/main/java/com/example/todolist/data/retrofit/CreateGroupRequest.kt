package com.example.todolist.data.retrofit

import com.google.gson.annotations.SerializedName

data class CreateGroupRequest(
    @SerializedName("name") val name: String,
    @SerializedName("memberIds") val memberIds: List<String> = emptyList()
)
