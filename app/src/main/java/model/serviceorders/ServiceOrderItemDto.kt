package model.serviceorders



data class ServiceOrderItemDto(
    val id: Int,
    val name: String,
    val description: String?,
    val pivot: PivotDto?
)

data class PivotDto(
    val price_at_moment: Double
)