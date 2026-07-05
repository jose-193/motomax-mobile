package model.motos

data class CreateMotoRequest(
    val client_id: Int,
    val marca: String,
    val modelo: String,
    val placa: String,
    val kilometraje: Int?,
    val anio: Int?,
    val color: String?,
    val tipo: String?,
    val notas: String?
)