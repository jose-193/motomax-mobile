package model.domain

import model.services.Service

data class Appointment(
    val clientName: String,
    val phone1: String,
    val plate: String,
    val brand: String,
    val model: String,
    val displacement: String,
    val year: String,
    val mileage: String,

    // 🔥 CAMBIO IMPORTANTE
    val mechanic_id: Int?, // null si no se asigna

    val problemDescription: String,
    val selectedServices: List<String>,
    val laborCost: Double,
    val partsCost: Double,
    val totalCost: Double,
    val entryDate: String,
    val status: String,

    val services: List<Service> = emptyList()
)