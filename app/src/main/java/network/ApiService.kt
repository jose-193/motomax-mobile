package com.example.parcial_sebastiangranoblesardila.network

import model.Inventories.InventoryItem
import model.Inventories.InventoryMovement

import model.auth.ChangePasswordRequest
import model.auth.LoginRequest
import model.auth.LoginResponse
import model.auth.RegisterRequest
import model.auth.RegisterResponse
import model.clients.ClientCreateRequest
import model.clients.ClientCreateResponse
import model.clients.ClientDetail
import model.motos.MotoDetailDto
import model.motos.MotoDto
import model.clients.ClientDto
import model.motos.CreateMotoRequest
import model.serviceorders.ServiceOrder
import model.serviceorders.ServiceOrderRequest
import model.serviceorders.ServiceOrderResponse
import model.services.InspectionItem
import model.serviceorders.Mechanic
import model.serviceorders.UpdateStatusResponse
import model.services.Category
import model.services.CreateServiceRequest
import model.services.Service
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path

interface ApiService {

    // LOGIN
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>


    // CREAR ORDEN
    @POST("api/service-orders")
    suspend fun createServiceOrder(
        @Header("Authorization") token: String,
        @Body request: ServiceOrderRequest
    ): Response<ServiceOrderResponse>

    @GET("api/service-orders")
    suspend fun getAppointments(
        @Header("Authorization") token: String
    ): Response<List<ServiceOrderResponse>>


    @POST("api/change-password")
    suspend fun changePassword(
        @Header("Authorization") token: String, // Bearer token
        @Body request: ChangePasswordRequest
    ): Response<Unit> // o Response<ApiResponse> si tu backend devuelve algo

    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @GET("api/mechanics")
    suspend fun getMechanics(): List<Mechanic>

    @GET("api/services")
    suspend fun getServices(): List<Service>

    @Multipart
    @POST("api/service-orders")
    suspend fun createOrderMultipart(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part services: List<MultipartBody.Part>,
        @Part images: List<MultipartBody.Part>
    ): Response<ServiceOrderResponse>

    @GET("api/inspection-items")
    suspend fun getInspectionItems(
        @Header("Authorization") token: String
    ): Response<List<InspectionItem>>



    @GET("api/inventory-items")
    suspend fun getInventory(): List<InventoryItem>

    @GET("api/inventory-items/{id}")
    suspend fun getInventoryItem(
        @Path("id") id: Int
    ): InventoryItem

    @PUT("api/inventory-items/{id}")
    suspend fun updateInventoryItem(
        @Path("id") id: Int,
        @Body item: InventoryItem
    ): InventoryItem

    @GET("api/motos") // la ruta de tu endpoint
    suspend fun getMotos(): List<MotoDto>

    @GET("api/motos/{id}")
    suspend fun getMoto(@Path("id") id: Int): MotoDto

    @GET("api/motos/{id}")
    suspend fun getMotoById(
        @Path("id") id: Int
    ): MotoDetailDto
    @GET("api/clients")
    suspend fun getClients(): List<ClientDto>

    @DELETE("api/clients/{id}")
    suspend fun deleteClient(
        @Path("id") id: Int
    )

    @GET("api/clients/{id}")
    suspend fun getClientDetail(
        @Path("id") id: Int
    ): ClientDetail

    @POST("api/clients")
    suspend fun createClient(
        @Body client: ClientCreateRequest
    ): ClientCreateResponse

    @POST("api/motos")
    suspend fun createMoto(
        @Body request: CreateMotoRequest
    )
    @GET("api/services/{id}")
    suspend fun getServiceDetail(
        @Path("id") id: Int
    ): Service

    @GET("api/service-orders")
    suspend fun getServiceOrders(): List<ServiceOrder>

    @GET("api/service-orders/{id}")
    suspend fun getOrderById(
        @Path("id") id: Int
    ): Response<ServiceOrderResponse>

    @PATCH("api/service-orders/{id}/status")
    suspend fun updateStatus(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): Response<UpdateStatusResponse>

    @GET("api/inventory-movements/historial")
    suspend fun getInventoryMovements(): List<InventoryMovement>

    @POST("api/services")
    suspend fun createService(
        @Body request: CreateServiceRequest
    ): Service

    @GET("api/service-categories")
    suspend fun getCategories(): List<Category>

    @DELETE("api/services/{id}")
    suspend fun deleteService(@Path("id") id: Int)


    @PUT("api/services/{id}")
    suspend fun updateService(
        @Path("id") id: Int,
        @Body request: CreateServiceRequest
    ): Service

}
