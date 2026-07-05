package viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import repository.MotoRepository
import model.motos.MotoDto

class MotoViewModel(
    private val repository: MotoRepository
) : ViewModel() {

    private val _motos = MutableLiveData<List<MotoDto>>(emptyList())
    val motos: LiveData<List<MotoDto>> = _motos

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    init {
        loadMotos()
    }

    private fun loadMotos() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val result = repository.getMotos() // ✅ llamada suspend
                _motos.value = result ?: emptyList()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}