package model.clients

data class ClientCreateRequest(
    val name: String,
    val phone: String,
    val email: String?
)