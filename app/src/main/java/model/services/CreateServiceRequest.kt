package model.services

data class CreateServiceRequest(
    val name: String,
    val description: String?,
    val price: Double,
    val estimated_time: String?,
    val service_category_id: Int,
    val is_active: Int
)