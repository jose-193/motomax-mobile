package model.motos

import model.clients.ClientDto

data class MotoDto(
    val id: Int,
    val placa: String,
    val marca: String,
    val modelo: String,
    val anio: Int?,
    val kilometraje: Int,
    val client: ClientDto?,
    val tipo: String,
    val color: String,
    val aceite_recomendado: String,
    val kilometraje_cambio: Int
)