package repository

import com.example.parcial_sebastiangranoblesardila.network.ApiService
import model.Inventories.InventoryMovement

class InventoryMovementRepository(private val api: ApiService) {

    suspend fun getMovements(): List<InventoryMovement> {
        return api.getInventoryMovements()
    }
}