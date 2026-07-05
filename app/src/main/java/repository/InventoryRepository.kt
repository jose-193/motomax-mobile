package repository

import com.example.parcial_sebastiangranoblesardila.network.ApiService
import model.Inventories.InventoryItem

class InventoryRepository(private val api: ApiService) {

    suspend fun getInventory(): List<InventoryItem> {
        return api.getInventory()
    }
    suspend fun getInventoryItem(id: Int): InventoryItem {
        return api.getInventoryItem(id)
    }
    suspend fun updateInventoryItem(id: Int, item: InventoryItem): InventoryItem {
        return api.updateInventoryItem(id, item)
    }

}