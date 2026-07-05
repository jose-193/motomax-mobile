package viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import model.services.Service
import repository.ServiceRepository
class ServiceDetailViewModel(
    private val repository: ServiceRepository
) : ViewModel() {

    private val _service = MutableStateFlow<Service?>(null)
    val service: StateFlow<Service?> = _service

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadService(id: Int) {

        viewModelScope.launch {

            try {

                val result = repository.getServiceDetail(id)
                _service.value = result

            } catch (e: Exception) {

                _error.value = e.localizedMessage ?: "Error cargando servicio"

            } finally {

                _loading.value = false
            }
        }
    }
    fun deleteService(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteService(id)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}