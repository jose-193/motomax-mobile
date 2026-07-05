package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repository.ServiceRepository

class ServiceDetailViewModelFactory(
    private val repository: ServiceRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(ServiceDetailViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return ServiceDetailViewModel(repository) as T

        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}