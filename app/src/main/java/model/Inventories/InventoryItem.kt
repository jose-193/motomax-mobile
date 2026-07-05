package model.Inventories

data class InventoryItem(
    val id: Int,
    val name: String,
    val barcode: String?,
    val brand: String?,
    val model: String?,
    val description: String?,

    val stock: Int,
    val min_stock: Int,

    val unit: String?,
    val purchase_price: Int?,
    val sale_price: Int?,

    val is_active: Int,
    val category_id: Int?,
    val category: Category?
)

data class Category(
    val id: Int,
    val name: String
)