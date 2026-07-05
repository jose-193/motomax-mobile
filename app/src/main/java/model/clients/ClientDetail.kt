package model.clients

import model.motos.MotoDto


data class ClientDetail(
    val id: Int,
    val name: String,
    val phone: String?,
    val email: String?,
    val created_at: String?,
    val motos: List<MotoDto>
)