package viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import model.serviceorders.ServiceOrderResponse
import repository.ServiceOrderRepository

class OrderDetailViewModel(
    private val repository: ServiceOrderRepository,
    private val orderId: Int
) : ViewModel() {

    var order by mutableStateOf<ServiceOrderResponse?>(null)
        private set

    var isLoading by mutableStateOf(true)
        private set

    init {
        fetchOrder()
    }

    fun fetchOrder() {
        viewModelScope.launch {
            isLoading = true
            order = repository.getOrder(orderId)
            isLoading = false
        }
    }

    fun changeStatus(newStatus: String) {
        viewModelScope.launch {
            val updated = repository.updateStatus(orderId, newStatus)
            if (updated != null) {
                order = updated
            }
        }
    }
}