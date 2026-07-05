package model.ui
import model.services.Service



data class AppointmentUi(
    val id: Int,
    val placa: String,
    val cliente: String,
    val manoObra: Double,
    val status: String,
    val servicios: List<Service> = emptyList()
)
