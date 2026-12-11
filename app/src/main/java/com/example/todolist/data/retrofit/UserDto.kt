package com.example.todolist.data.retrofit

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("photoUrl") val photoUrl: String? = null
)
