package model.serviceorders

import model.clients.ClientDto
import model.motos.MotoDto
import model.services.InspectionValueDto
import model.serviceorders.Mechanic
import model.services.Service

data class ServiceOrderResponse(
    val id: Int,
    val status: String,

    val labor_cost: Double,
    val parts_cost: Double,
    val total_cost: Double,

    val entry_date: String,
    val commitment_date: String?,
    val problem_description: String?,

    val client: ClientDto?,
    val moto: MotoDto?,
    val mechanic: Mechanic?,

    val services: List<ServiceOrderItemDto>,
    val images: List<ImageDto>,
    val inspection_values: List<InspectionValueDto>
)