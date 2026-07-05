package viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import repository.ClientRepository
import model.clients.ClientDto


class ClientViewModel(
    private val repo: ClientRepository
) : ViewModel() {

    var clients by mutableStateOf<List<ClientDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)

    fun loadClients() {
        viewModelScope.launch {
            isLoading = true
            try {
                clients = repo.getClients()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            isLoading = false
        }
    }

    fun deleteClient(id: Int) {
        viewModelScope.launch {
            try {
                repo.deleteClient(id)
                loadClients()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}