package model.services

import model.serviceorders.PivotDto

data class Service(
    val id: Int,
    val name: String,
    val price: Double,
    val description: String?,
    val estimated_time: String?,
    val service_category_id: Int,
    val category: Category,
    val is_active: Int
)

data class Category(
    val id: Int,
    val name: String
)

