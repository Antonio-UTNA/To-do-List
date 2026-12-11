package com.example.todolist.data.retrofit

import com.google.gson.annotations.SerializedName

data class AuthRequest(
    @SerializedName("name") val name: String,
    @SerializedName("password") val password: String
)
