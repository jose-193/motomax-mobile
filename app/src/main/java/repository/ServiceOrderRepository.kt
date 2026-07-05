package repository

import com.example.parcial_sebastiangranoblesardila.network.ApiService
import model.serviceorders.ServiceOrder
import model.serviceorders.ServiceOrderResponse
import model.serviceorders.UpdateStatusResponse
import retrofit2.Response

class ServiceOrderRepository(
    private val api: ApiService
) {

    suspend fun getOrders(): List<ServiceOrder> {
        return api.getServiceOrders()
    }

    suspend fun getOrder(id: Int): ServiceOrderResponse? {
        val response = api.getOrderById(id)
        return if (response.isSuccessful) response.body() else null
    }

    suspend fun updateStatus(id: Int, status: String): ServiceOrderResponse? {
        val response: Response<UpdateStatusResponse> = api.updateStatus(id, mapOf("status" to status))
        return if (response.isSuccessful) {
            response.body()?.order
        } else null
    }
}