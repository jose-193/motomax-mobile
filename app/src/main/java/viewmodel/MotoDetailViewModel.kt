package viewmodel

import androidx.lifecycle.*
import kotlinx.coroutines.launch
import model.motos.MotoDetailDto
import repository.MotoRepository

class MotoDetailViewModel(
    private val repository: MotoRepository
) : ViewModel() {

    private val _moto = MutableLiveData<MotoDetailDto?>()
    val moto: LiveData<MotoDetailDto?> = _moto

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadMoto(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _moto.value = repository.getMotoById(id)
            } catch (e: Exception) {
                _error.value = "Error cargando moto"
            } finally {
                _isLoading.value = false
            }
        }
    }
}