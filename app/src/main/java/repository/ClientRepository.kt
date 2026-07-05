package repository

import com.example.parcial_sebastiangranoblesardila.network.ApiService
import model.clients.ClientCreateRequest
import model.clients.ClientCreateResponse
import model.clients.ClientDetail
import model.clients.ClientDto

class ClientRepository(private val api: ApiService) {

    suspend fun getClients(): List<ClientDto> {
        return api.getClients()
    }

    suspend fun deleteClient(id: Int) {
        api.deleteClient(id)
    }

        suspend fun getClientDetail(id: Int): ClientDetail {
            return api.getClientDetail(id)
        }


    suspend fun createClient(
        name: String,
        phone: String,
        email: String?
    ): ClientCreateResponse {

        val request = ClientCreateRequest(
            name = name,
            phone = phone,
            email = email
        )

        return api.createClient(request)
    }

}