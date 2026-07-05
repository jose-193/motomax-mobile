package model.clients

data class ClientDto(
    val id: Int,
    val name: String,
    val phone: String?,
    val email: String?,
    val created_at: String?
)