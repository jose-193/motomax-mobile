package model.services

data class InspectionValueDto(
    val id: Int,
    val value: Int,
    val item: InspectionItem?,
    val observaciones: String?
)

data class InspectionItem(
    val id: Int,
    val name: String
)