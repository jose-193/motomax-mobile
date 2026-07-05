package model.auth

data class RegisterRequest(
    val name: String,     // coincide con 'name' del backend
    val email: String,    // coincide con 'email'
    val password: String, // coincide con 'password'
    val password_confirmation: String // importante, tu backend usa 'confirmed'
)