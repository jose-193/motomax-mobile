package model.serviceorders

import model.network.ClientRequest
import model.network.MotoRequest
import model.services.Service

data class ServiceOrderRequest(
    val client: ClientRequest,
    val moto: MotoRequest,
    val mechanic_id: Int?,
    val problem_description: String?,
    val labor_cost: Double,
    val parts_cost: Double,
    val total_cost: Double,
    val status: String,
    val entry_date: String,
    val services: List<Service>
)

data class ServiceRequestItem(
    val id: Int,
    val price: Double
)