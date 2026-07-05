package com.example.parcial_sebastiangranoblesardila.repository

import android.content.Context
import android.util.Log
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import com.example.parcial_sebastiangranoblesardila.util.TokenManager
import com.google.gson.Gson
import retrofit2.Response
import model.auth.ChangePasswordRequest
import model.auth.LoginRequest
import model.auth.LoginResponse
import model.auth.RegisterRequest
import model.auth.User
import model.network.ClientRequest
import model.network.MotoRequest
import model.serviceorders.ServiceOrderRequest
import model.serviceorders.ServiceOrderResponse
import model.services.InspectionItem
import model.serviceorders.Mechanic
import model.services.Service
import model.serviceorders.ServiceOrder
import okhttp3.MultipartBody
import okhttp3.RequestBody

class UserRepository(private val context: Context) {

    private val api = RetrofitInstance.getApiService(context)
    private val prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE)
    private val gson = Gson()

    // --------------------
    // LOGIN
    // --------------------
    suspend fun login(email: String, password: String): Boolean {
        val response: Response<LoginResponse> = api.login(LoginRequest(email, password))
        if (!response.isSuccessful) return false

        val body = response.body() ?: return false
        TokenManager.save(context, body.token)
        saveCurrentUser(body.user)
        return true
    }

    private fun saveCurrentUser(user: User) {
        val json = gson.toJson(user)
        prefs.edit().putString("current_user", json).apply()
    }

    fun getCurrentUser(): User? {
        val json = prefs.getString("current_user", null)
        return json?.let { gson.fromJson(it, User::class.java) }
    }

    fun logout() {
        TokenManager.clear(context)
        prefs.edit().remove("current_user").apply()
    }
    // --------------------
// MECÁNICOS
// --------------------
    suspend fun getMechanics(): List<Mechanic>? {
        return try {
            api.getMechanics()  // ✅ sin pasar token
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // --------------------
// SERVICIOS
// --------------------
    suspend fun getServices(): List<Service>? {
        return try {
            api.getServices()  // ✅ sin pasar token
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }



    // --------------------
    // CREAR ORDEN
    // --------------------
    suspend fun createServiceOrder(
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
    ): ServiceOrderResponse? {

        return try {
            val token = TokenManager.get(context) ?: return null

            val request = ServiceOrderRequest(
                client = client,
                moto =  moto,
                mechanic_id = mechanicId,
                problem_description = problemDescription,
                labor_cost = laborCost,
                parts_cost = partsCost,
                total_cost = totalCost,
                status = status,
                entry_date = entryDate,
                services = services
            )

            val response = api.createServiceOrder(
                "Bearer $token",
                request
            )

            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Boolean {
        return try {
            val token = TokenManager.get(context) ?: return false // tu token guardado
            val request = ChangePasswordRequest(
                current_password = currentPassword,
                new_password = newPassword
            )
            val response = api.changePassword("Bearer $token", request) // ✅ pasamos token + request
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // En UserRepository
    suspend fun register(fullName: String, email: String, password: String): Boolean {
        return try {
            val request = RegisterRequest(
                name = fullName,
                email = email,
                password = password,
                password_confirmation = password
            )
            val response = api.register(request)
            response.isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getAppointments(): Response<List<ServiceOrderResponse>>? {
        val token = TokenManager.get(context) ?: return null
        Log.d("UserRepository", "Fetching appointments with token: $token")

        return try {
            val response = api.getAppointments("Bearer $token")
            Log.d("UserRepository", "Response code: ${response.code()}, message: ${response.message()}")
            response
        } catch (e: Exception) {
            Log.e("UserRepository", "Network error: ${e.message}")
            null
        }
    }
    fun hasActiveSession(): Boolean {
        return TokenManager.get(context) != null
    }
    suspend fun createServiceOrderMultipart(
        parts: Map<String, RequestBody>,
        serviceParts: List<MultipartBody.Part>,
        imageParts: List<MultipartBody.Part>
    ): ServiceOrderResponse? {

        val response = api.createOrderMultipart(
            parts,
            serviceParts,
            imageParts
        )

        if (response.isSuccessful) {
            return response.body()
        } else {
            throw Exception("Error backend: ${response.code()}")
        }
    }
    // UserRepository.kt
    suspend fun getInspectionItems(): List<InspectionItem>? {
        val token = TokenManager.get(context) ?: return null

        return try {
            val response = api.getInspectionItems("Bearer $token")

            if (response.isSuccessful) {
                response.body()
            } else {
                Log.e("UserRepository", "Error checklist: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("UserRepository", "Network error checklist", e)
            null
        }
    }








}




