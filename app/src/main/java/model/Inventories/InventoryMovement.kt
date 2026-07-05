package model.Inventories

import model.clients.ClientDto

data class InventoryMovement(
    val id: Int,
    val type: String,
    val quantity: Int,
    val reason: String?,
    val purchase_price: Double?,
    val sale_price: Double?,
    val profit: Double?,
    val created_at: String,
    val item: InventoryItem?,
    val client: ClientDto?
)