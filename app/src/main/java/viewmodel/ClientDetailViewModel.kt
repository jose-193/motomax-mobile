package viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import model.clients.ClientDetail
import repository.ClientRepository

class ClientDetailViewModel(
    private val repo: ClientRepository
) : ViewModel() {

    var client by mutableStateOf<ClientDetail?>(null)
        private set

    fun loadClient(id: Int) {
        viewModelScope.launch {
            try {
                client = repo.getClientDetail(id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}