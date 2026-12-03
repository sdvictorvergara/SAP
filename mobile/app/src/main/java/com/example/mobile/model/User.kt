package com.example.mobile.model

data class LoginRequest(val username: String, val password: String)

data class User(val id: Int, val name: String, val email: String, val role: String)
