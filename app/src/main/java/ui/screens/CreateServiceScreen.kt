package ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import kotlinx.coroutines.launch
import model.services.CreateServiceRequest
import repository.ServiceRepository
import viewmodel.CreateServiceViewModel
import viewmodel.CreateServiceViewModelFactory

@Composable
fun CreateServiceScreen(
    navController: NavController,
    serviceId: Int? = null // 👈 clave
){
    val context = LocalContext.current
    val api = RetrofitInstance.getApiService(context)
    val repository = ServiceRepository(api)

    val viewModel: CreateServiceViewModel = viewModel(
        factory = CreateServiceViewModelFactory(repository)
    )

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var estimatedTime by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedCategoryName by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }

    val categories = viewModel.categories
    LaunchedEffect(serviceId) {
        if (serviceId != null) {
            val service = viewModel.getServiceById(serviceId)

            name = service.name
            description = service.description ?: ""
            price = service.price.toInt().toString()
            estimatedTime = service.estimated_time ?: ""
            selectedCategoryId = service.category.id
            selectedCategoryName = service.category.name
        }
    }
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Crear Servicio", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción") })
        OutlinedTextField(
            value = price,
            onValueChange = {
                // SOLO permite números
                if (it.all { char -> char.isDigit() }) {
                    price = it
                }
            },
            label = { Text("Precio") }
        )

        OutlinedTextField(value = estimatedTime, onValueChange = { estimatedTime = it }, label = { Text("Tiempo estimado") })
        Column {
            OutlinedTextField(
                value = selectedCategoryName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Categoría") },
                modifier = Modifier.fillMaxWidth()
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = {
                            selectedCategoryName = category.name
                            selectedCategoryId = category.id
                            expanded = false
                        }
                    )
                }
            }

            Button(onClick = { expanded = true }) {
                Text("Seleccionar categoría")
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val request = CreateServiceRequest(
                    name = name,
                    description = description,
                    price = price.toDouble(),
                    estimated_time = estimatedTime,
                    service_category_id = selectedCategoryId!!,
                    is_active = 1
                )

                scope.launch {
                    val success = if (serviceId == null) {
                        viewModel.createService(request)
                    } else {
                        viewModel.updateService(serviceId, request)
                    }

                    if (success) {
                        navController.popBackStack()
                    }
                }
            }
        ) {
            Text(if (serviceId == null) "Crear" else "Actualizar")
        }

        viewModel.error?.let {
            Text(it, color = Color.Red)
        }
    }
}