package model.motos

import model.clients.ClientDto
import model.serviceorders.ServiceOrderResponse


data class MotoDetailDto(
    val id: Int,
    val placa: String,
    val marca: String,
    val modelo: String,
    val anio: Int?,
    val kilometraje: Int,
    val color: String?,
    val tipo: String?,
    val aceite_recomendado: String?,
    val client: ClientDto?,
    val service_orders: List<ServiceOrderResponse>?
)
