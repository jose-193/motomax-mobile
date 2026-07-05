package com.example.parcial_sebastiangranoblesardila.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import model.services.Service
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ServiceViewModel : ViewModel() {

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadServices(context: Context) {
        viewModelScope.launch {
            try {
                val api = RetrofitInstance.getApiService(context)
                val serviceList: List<Service> = api.getServices() // devuelve la lista directa
                _services.value = serviceList
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Error desconocido"
            }
        }
    }
}
