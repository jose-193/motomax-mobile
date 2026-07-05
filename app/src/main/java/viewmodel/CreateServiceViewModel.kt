package viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parcial_sebastiangranoblesardila.network.ApiService
import kotlinx.coroutines.launch
import model.services.Category
import model.services.CreateServiceRequest
import model.services.Service
import repository.ServiceRepository

class CreateServiceViewModel(private val repository: ServiceRepository) : ViewModel() {

    var categories by mutableStateOf<List<Category>>(emptyList())
        private set

    var loadingCategories by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)

    init {
        fetchCategories()
    }

    private fun fetchCategories() {
        viewModelScope.launch {
            loadingCategories = true
            try {
                categories = repository.getCategories()
            } catch (e: Exception) {
                error = e.message
            } finally {
                loadingCategories = false
            }
        }
    }

    suspend fun createService(request: CreateServiceRequest): Boolean {
        return try {
            repository.createService(request)
            true
        } catch (e: Exception) {
            error = e.message
            false
        }
    }

    suspend fun updateService(id: Int, request: CreateServiceRequest): Boolean {
        return try {
            repository.updateService(id, request)
            true
        } catch (e: Exception) {
            error = e.message
            false
        }
    }
    suspend fun getServiceById(id: Int): Service {
        return repository.getServiceDetail(id)
    }
}