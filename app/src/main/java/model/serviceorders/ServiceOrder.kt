package model.serviceorders

import model.clients.ClientDto
import model.motos.MotoDto

data class ServiceOrder(
    val id: Int,
    val client: ClientDto?,
    val moto: MotoDto?,
    val mechanic: Mechanic?,
    val status: String,
    val entry_date: String,
    val commitment_date: String?,
    val total_cost: Double,
    val services: List<OrderService>? = emptyList()  // <--- lista de servicios
)

data class OrderService(
    val id: Int,
    val name: String,
    val price_at_moment: Double,  // <--- precio al momento de la orden
    val description: String?
)