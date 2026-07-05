package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import model.serviceorders.ServiceOrder
import repository.ServiceOrderRepository

class ServiceOrderViewModel(
    private val repository: ServiceOrderRepository
) : ViewModel() {

    private val _orders = MutableStateFlow<List<ServiceOrder>>(emptyList())
    val orders: StateFlow<List<ServiceOrder>> = _orders

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading

    fun loadOrders() {

        viewModelScope.launch {

            try {

                val result = repository.getOrders()
                _orders.value = result

            } catch (e: Exception) {

                e.printStackTrace()

            } finally {

                _loading.value = false

            }

        }

    }

}