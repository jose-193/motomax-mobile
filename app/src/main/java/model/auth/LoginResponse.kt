package model.auth

import model.auth.User

data class LoginResponse(
    val token: String,
    val user: User
)