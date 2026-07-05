package com.example.parcial_sebastiangranoblesardila.presentation

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close


import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.parcial_sebastiangranoblesardila.viewmodel.UserViewModel
import model.serviceorders.Mechanic
import model.services.Service
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.foundation.interaction.MutableInteractionSource

import com.example.parcial_sebastiangranoblesardila.R
import model.services.InspectionItemUi

import ui.theme.*
import android.widget.Toast
import androidx.compose.foundation.gestures.detectTapGestures

import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import android.util.Patterns


private const val TAG_BACKEND = "APPOINTMENT_BACKEND"



@Composable
fun AppointmentScreen(
    navController: NavController,
    userViewModel: UserViewModel
) {

    val mechanics by userViewModel.mechanics.collectAsState()
    val services by userViewModel.services.collectAsState()
    val inspectionItems by userViewModel.inspectionItems.collectAsState()
    val inspectionItemsUi = inspectionItems.map { item ->
        InspectionItemUi(
            id = item.id,
            name = item.name,
            checked = false,
            observaciones = ""
        )
    }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        userViewModel.fetchMechanics()
        userViewModel.fetchServices()
        userViewModel.fetchInspectionItems()
    }

    AppointmentForm(
        mechanics = mechanics,
        services = services,
        inspectionItems = inspectionItemsUi,
        onSubmit = { parts, serviceParts, imageParts ->

            userViewModel.createOrderMultipart(parts, serviceParts, imageParts)

            Toast.makeText(
                context,
                "Orden creada correctamente",
                Toast.LENGTH_LONG
            ).show()

            navController.navigate("main_route") {
                popUpTo("appointment") { inclusive = true }
            }
        }
    )
}
fun isValidEmail(email: String): Boolean {
    if (email.isBlank()) return true
    return Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

fun isValidPlate(plate: String): Boolean {

    val regexMoto1 = Regex("^[A-Z]{3}[0-9]{2}[A-Z]$")
    val regexMoto2 = Regex("^[A-Z]{3}[0-9]{3}$")

    return regexMoto1.matches(plate) || regexMoto2.matches(plate)
}

fun getYearRange(): String {

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    return "1900 - $currentYear"
}

fun isValidYear(year: String): Boolean {

    if (year.isBlank()) return true

    val y = year.toIntOrNull() ?: return false
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    return y in 1900..currentYear
}
@Composable
fun AppointmentForm(
    mechanics: List<Mechanic>,
    services: List<Service>,
    inspectionItems: List<InspectionItemUi>,
    onSubmit: (
        Map<String, RequestBody>,
        List<MultipartBody.Part>,
        List<MultipartBody.Part>
    ) -> Unit
) {

    val scroll = rememberScrollState()
    val context = LocalContext.current

    // CLIENTE
    var clientName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }

    // MOTO
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    var kilometraje by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var aceiteRecomendado by remember { mutableStateOf("") }
    var kilometrajeCambio by remember { mutableStateOf("") }


    // FECHAS
    var entryDate by remember { mutableStateOf("") }
    var commitmentDate by remember { mutableStateOf("") }

    // MECÁNICO
    var selectedMechanic by remember { mutableStateOf<Mechanic?>(null) }

    // SERVICIOS
    val selectedServices = remember { mutableStateListOf<Service>() }

    // INSPECCIÓN
    var inspectionState by remember(inspectionItems) {
        mutableStateOf(inspectionItems)
    }
    // COSTOS
    var laborCost by remember { mutableStateOf("") }

    // FOTOS
    val photoUris = remember { mutableStateListOf<Uri>() }

    val servicesTotal = selectedServices.sumOf { it.price }

    val laborCostValue = laborCost.toDoubleOrNull() ?: 0.0

    val totalCost = servicesTotal + laborCostValue
    val formValid =
        clientName.isNotBlank() &&
                phone.length == 10 &&
                isValidEmail(email) &&
                isValidPlate(plate) &&
                isValidYear(year) &&
                entryDate.isNotBlank() &&
                selectedServices.isNotEmpty()

    val errors = mutableListOf<String>()

    if (clientName.isBlank())
        errors.add("El nombre del cliente es obligatorio")

    if (phone.length != 10)
        errors.add("El celular debe tener 10 dígitos")

    if (!isValidEmail(email))
        errors.add("Ingrese un correo electrónico válido")

    if (!isValidPlate(plate))
        errors.add("La placa debe ser ABC12A o ABC123")

    if (!isValidYear(year))
        errors.add("El año debe estar entre ${getYearRange()}")

    if (entryDate.isBlank())
        errors.add("Debe seleccionar fecha de entrada")

    if (selectedServices.isEmpty())
        errors.add("Debe seleccionar al menos un servicio")
    val kmActual = kilometraje.toIntOrNull()
    val kmCambio = kilometrajeCambio.toIntOrNull()

    if (kmActual != null && kmCambio != null) {

        if (kmCambio < kmActual) {
            errors.add("El kilometraje del próximo cambio no puede ser menor al actual")
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        ClientSection(clientName, phone, email, plate,
            { clientName = it },
            { phone = it },
            { email = it },
            { plate = it })

        MotoSection(
            brand,
            model,
            color,
            year,
            kilometraje,
            tipo,
            notas,
            aceiteRecomendado,
            kilometrajeCambio,
            { brand = it },
            { model = it },
            { color = it },
            { year = it },
            { kilometraje = it },
            { tipo = it },
            { notas = it },
            { aceiteRecomendado = it },
            { kilometrajeCambio = it }
        )

        InspectionSection(
            items = inspectionState,
            onItemsChange = { inspectionState = it }
        )

        DatesSection(
            entryDate,
            commitmentDate,
            { entryDate = it },
            { commitmentDate = it }
        )

        MechanicSection(
            mechanics,
            selectedMechanic,
            { selectedMechanic = it }
        )

        ServicesSection(
            services,
            selectedServices
        )

        CostSection(
            laborCost,
            { laborCost = it }
        )
        CostSummary(
            servicesTotal = servicesTotal,
            laborCost = laborCostValue,
            total = totalCost
        )

        PhotosSection(
            photoUris
        )
        if (errors.isNotEmpty()) {

            Column {

                errors.forEach {

                    Text(
                        text = it,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }
            }
        }

        SubmitButton(true) {

            Log.d("EMAIL_DEBUG", "Email enviado: '$email'")

            val parts = mutableMapOf<String, RequestBody>()

            fun text(value: String) =
                value.toRequestBody("text/plain".toMediaTypeOrNull())

            parts["client[name]"] = text(clientName)
            parts["client[phone]"] = text(phone)
            if (email.isNotBlank()) {
                parts["client[email]"] = text(email)
            }

            parts["moto[placa]"] = text(plate)
            parts["moto[marca]"] = text(brand)
            parts["moto[modelo]"] = text(model)
            parts["moto[color]"] = text(color)
            parts["moto[anio]"] = text(year)

            kilometraje.toIntOrNull()?.let {
                parts["moto[kilometraje]"] = text(it.toString())
            }


            parts["moto[tipo]"] = text(tipo)
            parts["moto[notas]"] = text(notas)
            parts["moto[aceite_recomendado]"] = text(aceiteRecomendado)
            kilometrajeCambio.toIntOrNull()?.let {
                parts["moto[kilometraje_cambio]"] = text(it.toString())
            }
            parts["entry_date"] = text(entryDate)
            parts["commitment_date"] = text(commitmentDate)

            parts["labor_cost"] =
                text(if (laborCost.isBlank()) "0" else laborCost)
            parts["parts_cost"] = text(servicesTotal.toString())
            parts["total_cost"] = text(totalCost.toString())

            selectedMechanic?.let {
                parts["mechanic_id"] = text(it.id.toString())
            }



            val serviceParts = selectedServices.flatMapIndexed { index, service ->

                listOf(
                    MultipartBody.Part.createFormData(
                        "services[$index][id]",
                        service.id.toString()
                    ),
                    MultipartBody.Part.createFormData(
                        "services[$index][price]",
                        service.price.toString()
                    )
                )
            }

            val imageParts = photoUris.mapIndexed { index, uri ->

                val inputStream = context.contentResolver.openInputStream(uri)
                val file = File(context.cacheDir, "upload_$index.jpg")

                inputStream?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())

                MultipartBody.Part.createFormData(
                    "images[$index]",
                    file.name,
                    requestBody
                )
            }
            inspectionState.forEachIndexed { index, item ->

                if (item.checked) {

                    parts["inspection[$index][id]"] =
                        text(item.id.toString())

                    parts["inspection[$index][value]"] =
                        text("1")

                    parts["inspection[$index][observaciones]"] =
                        text(item.observaciones ?: "")
                }
            }
            if (clientName.isBlank() || phone.isBlank() || plate.isBlank()) {
                Log.e(TAG_BACKEND, "Campos obligatorios vacíos")
                return@SubmitButton
            }

            if (selectedServices.isEmpty()) {
                Log.e(TAG_BACKEND, "Debe seleccionar al menos un servicio")
                return@SubmitButton
            }

            if (year.isNotBlank()) {

                val y = year.toInt()

                val currentYear = Calendar.getInstance().get(Calendar.YEAR)

                if (y < 1900 || y > currentYear) {
                    Log.e(TAG_BACKEND, "Año inválido")
                    return@SubmitButton
                }
            }
            if (laborCostValue < 0) {
                Log.e(TAG_BACKEND, "La mano de obra no puede ser negativa")
                return@SubmitButton
            }
            // Validar email
            if (!isValidEmail(email)) {
                Log.e(TAG_BACKEND, "Email inválido (solo gmail.com o example.com)")
                return@SubmitButton
            }

// Validar placa
            if (!isValidPlate(plate)) {
                Log.e(TAG_BACKEND, "Placa inválida (5 a 6 caracteres)")
                return@SubmitButton
            }

// Validar año
            if (!isValidYear(year)) {
                Log.e(TAG_BACKEND, "Año inválido")
                return@SubmitButton
            }

// Validar fechas
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val entry = formatter.parse(entryDate)
            val commitment = formatter.parse(commitmentDate)

            if (commitment != null && entry != null && commitment.before(entry)) {
                Log.e(TAG_BACKEND, "La fecha de compromiso no puede ser menor que la de entrada")
                return@SubmitButton
            }


            val kmActual = kilometraje.toIntOrNull()
            val kmCambio = kilometrajeCambio.toIntOrNull()

            if (kmActual != null && kmCambio != null) {

                if (kmCambio < kmActual) {
                    Log.e(TAG_BACKEND, "Kilometraje de cambio menor al actual")
                    return@SubmitButton
                }
            }


            Log.d(TAG_BACKEND, "Enviando orden...")
            onSubmit(parts, serviceParts, imageParts)
        }
    }
}
@Composable
fun SectionTitle(title: String) {

    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = TextMain
    )
}
@Composable
fun ClientSection(
    clientName: String,
    phone: String,
    email: String,
    plate: String,
    onClientNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPlateChange: (String) -> Unit
) {

    SectionTitle("DATOS DEL CLIENTE")

    OutlinedTextField(
        value = clientName,
        onValueChange = onClientNameChange,
        label = { Text("Nombre Completo *") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = phone,
        onValueChange = {

            if (it.length <= 10 && it.all { c -> c.isDigit() }) {
                onPhoneChange(it)
            }
        },
        label = { Text("Celular *") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text("Email") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = plate,
        onValueChange = {

            val text = it.uppercase()

            if (text.length <= 6 && text.all { c -> c.isLetterOrDigit() }) {
                onPlateChange(text)
            }
        },
        label = { Text("Placa * (ABC12A o ABC123)") },
        modifier = Modifier.fillMaxWidth()
    )


}
@Composable
fun ServicesSection(
    services: List<Service>,
    selectedServices: MutableList<Service>
) {

    var searchQuery by remember { mutableStateOf("") }
    var dialogText by remember { mutableStateOf<String?>(null) }

    val servicesByCategory = services.groupBy { it.category.name }
    val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }

    val filteredServices = services.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    SectionTitle("SERVICIOS")

    // 🔍 BUSCADOR
    OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        label = { Text("Buscar servicio...") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(8.dp))

    // ⭐ SELECCIONADOS
    if (selectedServices.isNotEmpty()) {

        Text("Seleccionados", fontWeight = FontWeight.Bold, color = TextMain)

        Spacer(Modifier.height(6.dp))

        selectedServices.forEach { service ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {

                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = service.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = {
                                        dialogText = service.name
                                    }
                                )
                            }
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("$${service.price}")

                    Spacer(Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            selectedServices.remove(service)
                        }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        Divider(Modifier.padding(vertical = 8.dp))
    }

    // 🔍 MODO BÚSQUEDA
    if (searchQuery.isNotBlank()) {

        filteredServices.forEach { service ->

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {

                Checkbox(
                    checked = selectedServices.contains(service),
                    onCheckedChange = { checked ->
                        if (checked) selectedServices.add(service)
                        else selectedServices.remove(service)
                    }
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = service.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = {
                                    dialogText = service.name
                                }
                            )
                        }
                )

                Spacer(Modifier.width(8.dp))

                Text("$${service.price}", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(4.dp))
        }

    } else {

        // 🗂️ CATEGORÍAS
        servicesByCategory.forEach { (categoryName, servicesList) ->

            val expanded = expandedCategories[categoryName] ?: false

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(Modifier.padding(12.dp)) {

                    // 👉 CLICK AQUÍ (simple, limpio, sin bugs)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                expandedCategories[categoryName] = !expanded
                            }
                    ) {

                        Text(
                            categoryName,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(Icons.Default.ArrowDropDown, null)
                    }

                    if (expanded) {

                        Spacer(Modifier.height(6.dp))

                        servicesList.forEach { service ->

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Checkbox(
                                    checked = selectedServices.contains(service),
                                    onCheckedChange = { checked ->
                                        if (checked) selectedServices.add(service)
                                        else selectedServices.remove(service)
                                    }
                                )

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    text = service.name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onLongPress = {
                                                    dialogText = service.name
                                                }
                                            )
                                        }
                                )

                                Spacer(Modifier.width(8.dp))

                                Text("$${service.price}")
                            }

                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
        }
    }

    // 📦 DIALOG
    dialogText?.let { text ->

        AlertDialog(
            onDismissRequest = { dialogText = null },
            confirmButton = {
                TextButton(onClick = { dialogText = null }) {
                    Text("Cerrar")
                }
            },
            title = { Text("Servicio") },
            text = { Text(text) }
        )
    }
}
@Composable
fun SubmitButton(enabled: Boolean, onClick: () -> Unit) {

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) RedMain else Color.Gray
        )
    ) {
        Text("GENERAR ORDEN", fontWeight = FontWeight.Bold)
    }
}
@Composable
fun MotoSection(
    brand: String,
    model: String,
    color: String,
    year: String,
    kilometraje: String,
    tipo: String,
    notas: String,
    aceite: String,
    kmCambio: String,

    onBrandChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onKilometrajeChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNotasChange: (String) -> Unit,
    onAceiteChange: (String) -> Unit,
    onKmCambioChange: (String) -> Unit
) {

    SectionTitle("DATOS DE LA MOTO")

    OutlinedTextField(
        value = brand,
        onValueChange = onBrandChange,
        label = { Text("Marca") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = model,
        onValueChange = onModelChange,
        label = { Text("Modelo") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = color,
        onValueChange = onColorChange,
        label = { Text("Color") },
        modifier = Modifier.fillMaxWidth()
    )

    val yearRange = getYearRange()

    OutlinedTextField(
        value = year,
        onValueChange = {

            if (it.all { c -> c.isDigit() }) {
                onYearChange(it)
            }
        },
        label = { Text("Año (permitido $yearRange)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )


    OutlinedTextField(
        value = tipo,
        onValueChange = onTipoChange,
        label = { Text("Tipo de moto") },
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = aceite,
        onValueChange = onAceiteChange,
        label = { Text("Aceite recomendado") },
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = kilometraje,
        onValueChange = {

            if (it.all { c -> c.isDigit() }) {
                onKilometrajeChange(it)
            }
        },
        label = { Text("Kilometraje") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = kmCambio,
        onValueChange = {

            if (it.all { c -> c.isDigit() }) {
                onKmCambioChange(it)
            }
        },
        label = { Text("Kilometraje próximo cambio (≥ actual)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = notas,
        onValueChange = onNotasChange,
        label = { Text("Notas de la moto") },
        modifier = Modifier.fillMaxWidth()
    )
}
@Composable
fun InspectionSection(
    items: List<InspectionItemUi>,
    onItemsChange: (List<InspectionItemUi>) -> Unit
) {

    SectionTitle("INSPECCIÓN")

    items.forEachIndexed { index, item ->

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {

            Checkbox(
                checked = item.checked,
                onCheckedChange = { checked ->

                    val updated = items.toMutableList()
                    updated[index] = item.copy(checked = checked)

                    onItemsChange(updated)
                }
            )

            Spacer(Modifier.width(8.dp))

            Column(Modifier.weight(1f)) {

                Text(item.name, color = TextMain)

                if (item.checked) {

                    Spacer(Modifier.height(6.dp))

                    OutlinedTextField(
                        value = item.observaciones ?: "",
                        onValueChange = { text ->

                            val updated = items.toMutableList()
                            updated[index] =
                                item.copy(observaciones = text)

                            onItemsChange(updated)
                        },
                        label = { Text("Observaciones") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
@Composable
fun DatesSection(
    entryDate: String,
    commitmentDate: String,
    onEntryDateChange: (String) -> Unit,
    onCommitmentDateChange: (String) -> Unit
) {

    val today = Calendar.getInstance().timeInMillis

    SectionTitle("FECHAS")

    DatePickerField(
        label = "Fecha de Entrada",
        selectedDate = entryDate,
        onDateSelected = onEntryDateChange,
        minDate = today
    )

    DatePickerField(
        label = "Fecha de Compromiso",
        selectedDate = commitmentDate,
        onDateSelected = onCommitmentDateChange,
        minDate = today
    )
}
@Composable
fun MechanicSection(
    mechanics: List<Mechanic>,
    selectedMechanic: Mechanic?,
    onMechanicSelected: (Mechanic) -> Unit
) {

    SectionTitle("MECÁNICO")

    mechanics.forEach { mechanic ->

        Row(verticalAlignment = Alignment.CenterVertically) {

            RadioButton(
                selected = selectedMechanic == mechanic,
                onClick = { onMechanicSelected(mechanic) }
            )

            Text(mechanic.name, color = TextMain)
        }
    }
}
@Composable
fun CostSection(
    laborCost: String,
    onLaborCostChange: (String) -> Unit
) {

    SectionTitle("COSTOS")

    OutlinedTextField(
        value = laborCost,
        onValueChange = onLaborCostChange,
        label = { Text("Mano de Obra") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}
@Composable
fun PhotosSection(photoUris: MutableList<Uri>) {

    val context = LocalContext.current


    var currentPhotoUri by remember { mutableStateOf<Uri?>(null) }

    fun createImageFile(context: Context): File {

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            .format(Date())

        val storageDir = context.cacheDir

        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }

    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && currentPhotoUri != null) {

                if (photoUris.size >= 8) {
                    Log.e("PHOTOS", "Máximo 8 imágenes permitido")
                    return@rememberLauncherForActivityResult
                }

                photoUris.add(currentPhotoUri!!)
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {

                if (photoUris.size >= 8) {
                    Log.e("PHOTOS", "Máximo 8 imágenes permitido")
                    return@rememberLauncherForActivityResult
                }

                photoUris.add(it)
            }
        }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                currentPhotoUri?.let {
                    cameraLauncher.launch(it)
                }
            }
        }

    SectionTitle("FOTOS")

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

        Button(
            enabled = photoUris.size < 8,
            onClick = { galleryLauncher.launch("image/*") },
            colors = ButtonDefaults.buttonColors(containerColor = RedMain)
        ) {
            Text("SUBIR FOTO")
        }

        Button(
            enabled = photoUris.size < 8,
            onClick = {

                val file = createImageFile(context)

                currentPhotoUri = FileProvider.getUriForFile(
                    context,
                    context.packageName + ".fileprovider",
                    file
                )

                permissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        ) {
            Text("TOMAR FOTO")
        }
    }

    if (photoUris.isNotEmpty()) {

        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(top = 8.dp)
        ) {

            photoUris.forEach { uri ->

                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = null,
                    modifier = Modifier
                        .size(100.dp)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }
    }
}
@Composable
fun DatePickerField(
    label: String,
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    minDate: Long? = null
) {

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        R.style.RedDatePickerDialog,
        { _, y, m, d ->

            val selectedCalendar = Calendar.getInstance()
            selectedCalendar.set(y, m, d)

            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val formattedDate = formatter.format(selectedCalendar.time)

            onDateSelected(formattedDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    minDate?.let {
        datePickerDialog.datePicker.minDate = it
    }

    Box {

        OutlinedTextField(
            value = selectedDate,
            onValueChange = {},
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            enabled = false
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    datePickerDialog.show()
                }
        )
    }
}
@Composable
fun CostSummary(
    servicesTotal: Double,
    laborCost: Double,
    total: Double
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {

        Column(Modifier.padding(16.dp)) {

            Text("RESUMEN DE COSTOS", fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(8.dp))

            Text("Servicios: $${servicesTotal}")
            Text("Mano de obra: $${laborCost}")

            Divider(Modifier.padding(vertical = 6.dp))

            Text(
                "TOTAL: $${total}",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}