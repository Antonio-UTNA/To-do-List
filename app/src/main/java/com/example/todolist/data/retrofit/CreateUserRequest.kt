package com.example.todolist.data.retrofit

import com.google.gson.annotations.SerializedName

data class CreateUserRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("photoUrl") val photoUrl: String = "http://localhost"
)
