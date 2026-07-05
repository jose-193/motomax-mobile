package model.network

data class MotoRequest(
    val placa: String,
    val marca: String? = null,
    val modelo: String? = null,
    val anio: String? = null,
    val kilometraje: String? = null,
    val tipo: String? = null,
    val color: String? = null,
    val notas: String? = null
)