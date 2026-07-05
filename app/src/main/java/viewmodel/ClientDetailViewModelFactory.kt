package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import repository.ClientRepository

class ClientDetailViewModelFactory(
    private val repo: ClientRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(ClientDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClientDetailViewModel(repo) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}