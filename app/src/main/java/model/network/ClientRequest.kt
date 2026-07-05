package model.network

data class ClientRequest(
    val name: String,
    val phone: String,
    val email: String? = null
)