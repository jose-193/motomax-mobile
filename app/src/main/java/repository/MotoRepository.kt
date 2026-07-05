package repository

import com.example.parcial_sebastiangranoblesardila.network.ApiService
import model.motos.CreateMotoRequest
import model.motos.MotoDetailDto
import model.motos.MotoDto

class MotoRepository(private val api: ApiService) {

    // --------------------
    // OBTENER TODAS LAS MOTOS
    // --------------------
    suspend fun getMotos(): List<MotoDto>? {
        return try {
            api.getMotos()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // --------------------
    // OBTENER MOTO POR ID
    // --------------------

    suspend fun getMotoById(id: Int): MotoDetailDto {
        return api.getMotoById(id)
    }

    suspend fun createMoto(request: CreateMotoRequest) {
        api.createMoto(request)
    }
}