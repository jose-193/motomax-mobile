package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repository.ServiceOrderRepository
import viewmodel.OrderDetailViewModel

class OrderDetailViewModelFactory(
    private val repository: ServiceOrderRepository,
    private val orderId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OrderDetailViewModel(repository, orderId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}