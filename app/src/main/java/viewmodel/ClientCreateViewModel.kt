package viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import repository.ClientRepository

class ClientCreateViewModel(
    private val repository: ClientRepository
) : ViewModel() {

    var name by mutableStateOf("")
    var phone by mutableStateOf("")
    var email by mutableStateOf("")

    var loading by mutableStateOf(false)
    var success by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    fun createClient() {

        if (name.isBlank()) {
            error = "El nombre es obligatorio"
            return
        }

        loading = true

        viewModelScope.launch {

            try {

                repository.createClient(
                    name = name,
                    phone = phone,
                    email = if (email.isBlank()) null else email
                )

                success = true

            } catch (e: Exception) {

                error = "Error al registrar cliente"

            } finally {
                loading = false
            }

        }
    }

}