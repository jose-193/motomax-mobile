package model.services

data class InspectionItemUi(
    val id: Int,
    val name: String,
    val checked: Boolean = false,
    val observaciones: String? = null
)