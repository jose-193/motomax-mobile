package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repository.ClientRepository

class ClientCreateViewModelFactory(
    private val repository: ClientRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(ClientCreateViewModel::class.java)) {
            return ClientCreateViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }

}