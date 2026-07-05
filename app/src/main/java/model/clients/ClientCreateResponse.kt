package model.clients

data class ClientCreateResponse(
    val message: String,
    val client: ClientDto
)