package com.example.todolist.data.retrofit

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("access") val access: Boolean = false
)
