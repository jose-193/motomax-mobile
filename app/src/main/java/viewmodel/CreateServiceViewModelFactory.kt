package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.parcial_sebastiangranoblesardila.network.ApiService
import repository.ServiceRepository

class CreateServiceViewModelFactory(
    private val repository: ServiceRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CreateServiceViewModel(repository) as T
    }
}