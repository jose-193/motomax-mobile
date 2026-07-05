package viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import model.motos.CreateMotoRequest
import repository.MotoRepository

class CreateMotoViewModel(
    private val repository: MotoRepository
) : ViewModel() {

    var loading by mutableStateOf(false)
        private set

    suspend fun createMoto(request: CreateMotoRequest) {
        loading = true
        repository.createMoto(request)
        loading = false
    }
}