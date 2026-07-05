package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import model.motos.CreateMotoRequest
import repository.MotoRepository

class MotoCreateViewModel(
    private val repository: MotoRepository
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun createMoto(
        clientId: Int,
        marca: String,
        modelo: String,
        placa: String,
        anio: Int?,
        kilometraje: Int,
        color: String?,
        tipo: String?,
        notas: String?,
        onSuccess: () -> Unit
    ) {

        viewModelScope.launch {

            _loading.value = true
            _error.value = null

            try {

                val request = CreateMotoRequest(
                    client_id = clientId,
                    marca = marca,
                    modelo = modelo,
                    placa = placa,
                    anio = anio,
                    kilometraje = kilometraje,
                    color = color,
                    tipo = tipo,
                    notas = notas
                )

                repository.createMoto(request)

                onSuccess()

            } catch (e: Exception) {

                e.printStackTrace()
                _error.value = "Error registrando moto"

            } finally {

                _loading.value = false

            }

        }

    }

}