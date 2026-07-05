package repository


import com.example.parcial_sebastiangranoblesardila.network.ApiService
import model.services.Category
import model.services.CreateServiceRequest
import model.services.Service

class ServiceRepository(private val api: ApiService) {

    suspend fun getServices(): List<Service> {
        return api.getServices()
    }

    suspend fun getServiceDetail(id: Int): Service {
        return api.getServiceDetail(id)
    }

    suspend fun createService(request: CreateServiceRequest): Service {
        return api.createService(request)
    }
    suspend fun getCategories(): List<Category> {
        return api.getCategories()
    }
    suspend fun deleteService(id: Int) {
        api.deleteService(id)
    }
    suspend fun updateService(id: Int, request: CreateServiceRequest): Service {
        return api.updateService(id, request)
    }
}