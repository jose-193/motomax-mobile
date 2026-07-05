package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repository.ServiceOrderRepository

class ServiceOrderViewModelFactory(
    private val repository: ServiceOrderRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(ServiceOrderViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return ServiceOrderViewModel(repository) as T

        }

        throw IllegalArgumentException("Unknown ViewModel")

    }

}