package com.example.parcial_sebastiangranoblesardila.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parcial_sebastiangranoblesardila.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import model.auth.PasswordChangeLog
import model.auth.User
import model.network.ClientRequest
import model.network.MotoRequest
import model.serviceorders.ServiceOrderResponse
import model.services.InspectionItem
import model.serviceorders.Mechanic
import model.services.Service
import model.ui.AppointmentUi
import okhttp3.MultipartBody
import okhttp3.RequestBody
class UserViewModel(context: Context) : ViewModel() {

    private val repository = UserRepository(context)

    /* =========================
       AUTH / USER
    ========================= */

    private val _authState = MutableStateFlow<AuthState>(AuthState.IDLE)
    val authState: StateFlow<AuthState> = _authState

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.LOADING
            val success = repository.login(email, password)
            if (success) {
                _authState.value = AuthState.SUCCESS
                _user.value = repository.getCurrentUser()
                _errorMessage.value = null
            } else {
                _authState.value = AuthState.ERROR
                _errorMessage.value = "Correo o contraseña incorrectos 😢"
            }
        }
    }

    fun logout() {
        repository.logout()

        _user.value = null
        _appointmentsUi.value = emptyList()
        _services.value = emptyList()
        _mechanics.value = emptyList()
        _serviceOrderResult.value = null
        _authState.value = AuthState.IDLE
        _errorMessage.value = null
    }

    fun resetAuthState() {
        _authState.value = AuthState.IDLE
        _errorMessage.value = null
    }

    /* =========================
       MECÁNICOS
    ========================= */

    private val _mechanics = MutableStateFlow<List<Mechanic>>(emptyList())
    val mechanics: StateFlow<List<Mechanic>> = _mechanics

    fun fetchMechanics() {
        viewModelScope.launch {
            try {
                _mechanics.value = repository.getMechanics() ?: emptyList()
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar mecánicos 😵"
            }
        }
    }

    /* =========================
       SERVICIOS
    ========================= */

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services

    fun fetchServices() {
        viewModelScope.launch {
            try {
                _services.value = repository.getServices() ?: emptyList()
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar servicios 😵"
            }
        }
    }

    /* =========================
       CREAR ORDEN
    ========================= */

    private val _serviceOrderResult = MutableStateFlow<ServiceOrderResponse?>(null)
    val serviceOrderResult: StateFlow<ServiceOrderResponse?> = _serviceOrderResult

    fun createOrder(
        client: ClientRequest,
        moto: MotoRequest,
        mechanicId: Int?,
        problemDescription: String?,
        laborCost: Double,
        partsCost: Double,
        totalCost: Double,
        status: String,
        entryDate: String,
        services: List<Service>
    ) {
        viewModelScope.launch {
            try {
                _serviceOrderResult.value = repository.createServiceOrder(
                    client,
                    moto,
                    mechanicId,
                    problemDescription,
                    laborCost,
                    partsCost,
                    totalCost,
                    status,
                    entryDate,
                    services
                )
            } catch (e: Exception) {
                _errorMessage.value = "Error al crear la orden 😵"
            }
        }
    }


    fun createOrderMultipart(
        parts: Map<String, @JvmSuppressWildcards RequestBody>,
        serviceParts: List<MultipartBody.Part>,
        imageParts: List<MultipartBody.Part>
    ) {
        viewModelScope.launch {
            try {
                _serviceOrderResult.value = repository.createServiceOrderMultipart(
                    parts,
                    serviceParts,
                    imageParts
                )
            } catch (e: Exception) {
                Log.e("MULTIPART_ERROR", "Error creando orden", e)
                _errorMessage.value = "Error al crear la orden 😵"
            }
        }
    }

    /* =========================
       APPOINTMENTS (MAPEADOS)
    ========================= */

    private val _appointmentsUi = MutableStateFlow<List<AppointmentUi>>(emptyList())
    val appointmentsUi: StateFlow<List<AppointmentUi>> = _appointmentsUi

    fun fetchAppointments() {
        viewModelScope.launch {
            try {
                val response = repository.getAppointments() // Response<List<ServiceOrderResponse>>?

                if (response != null && response.isSuccessful) {
                    val appointments = response.body() ?: emptyList()
                    _appointmentsUi.value = appointments.map { dto ->
                        AppointmentUi(
                            id = dto.id,
                            placa = dto.moto?.placa ?: "Sin placa",
                            cliente = dto.client?.name ?: "Sin cliente",
                            manoObra = dto.labor_cost,
                            status = dto.status
                        )
                    }
                    Log.d("UserViewModel", "✅ Appointments cargados: ${_appointmentsUi.value.size}")
                } else {
                    _errorMessage.value = "Error al cargar órdenes: ${response?.code() ?: "Desconocido"}"
                }

            } catch (e: Exception) {
                Log.e("UserViewModel", "💥 Error al cargar citas", e)
                _errorMessage.value = "Error al cargar órdenes 😵"
            }
        }
    }



    /* =========================
       PASSWORD
    ========================= */

    private val _passwordChangeHistory =
        MutableStateFlow<List<PasswordChangeLog>>(emptyList())
    val passwordChangeHistory: StateFlow<List<PasswordChangeLog>> =
        _passwordChangeHistory

    fun addPasswordChangeLog(dateString: String) {
        viewModelScope.launch {
            _passwordChangeHistory.value += PasswordChangeLog(dateString)
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            _authState.value = AuthState.LOADING
            try {
                val success =
                    repository.changePassword(currentPassword, newPassword)
                if (success) {
                    _authState.value = AuthState.SUCCESS
                } else {
                    _authState.value = AuthState.ERROR
                    _errorMessage.value = "No se pudo cambiar la contraseña 😢"
                }
            } catch (e: Exception) {
                _authState.value = AuthState.ERROR
                _errorMessage.value = "Error desconocido 😵"
            }
        }
    }

    /* =========================
       REGISTER
    ========================= */

    fun register(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.LOADING
            try {
                val success = repository.register(fullName, email, password)
                _authState.value =
                    if (success) AuthState.SUCCESS else AuthState.ERROR
            } catch (e: Exception) {
                _authState.value = AuthState.ERROR
                _errorMessage.value = "Error desconocido 😵"
            }
        }
    }
    fun hasActiveSession(): Boolean {
        return repository.hasActiveSession()
    }
    fun loadCurrentUser() {
        _user.value = repository.getCurrentUser()
    }

    /* =========================
   INSPECCIÓN / CHECKLIST
========================= */
    private val _inspectionItems = MutableStateFlow<List<InspectionItem>>(emptyList())
    val inspectionItems: StateFlow<List<InspectionItem>> = _inspectionItems
    fun fetchInspectionItems() {
        viewModelScope.launch {
            try {
                _inspectionItems.value = repository.getInspectionItems() ?: emptyList()
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar la checklist 😵"
                Log.e("UserViewModel", "💥 Error fetchInspectionItems", e)
            }
        }
    }


}
