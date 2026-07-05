package ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import repository.MotoRepository
import repository.ClientRepository
import viewmodel.MotoCreateViewModel
import viewmodel.MotoCreateViewModelFactory
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance

@Composable
fun MotoCreateScreen(
    clientId: Int,
    navController: NavController
) {

    val context = LocalContext.current

    val viewModel: MotoCreateViewModel = viewModel(
        factory = MotoCreateViewModelFactory(
            MotoRepository(
                RetrofitInstance.getApiService(context)
            )
        )
    )

    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var placa by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var kilometraje by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Text(
            "Registrar moto",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text("Cliente ID: $clientId")

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = marca,
            onValueChange = { marca = it },
            label = { Text("Marca *") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = modelo,
            onValueChange = { modelo = it },
            label = { Text("Modelo *") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = placa,
            onValueChange = { placa = it },
            label = { Text("Placa *") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = anio,
            onValueChange = { anio = it },
            label = { Text("Año") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = kilometraje,
            onValueChange = { kilometraje = it },
            label = { Text("Kilometraje *") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = color,
            onValueChange = { color = it },
            label = { Text("Color") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = tipo,
            onValueChange = { tipo = it },
            label = { Text("Tipo") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = notas,
            onValueChange = { notas = it },
            label = { Text("Notas adicionales") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        if (loading) {

            CircularProgressIndicator()

        } else {

            Button(
                onClick = {

                    viewModel.createMoto(
                        clientId = clientId,
                        marca = marca,
                        modelo = modelo,
                        placa = placa,
                        anio = anio.toIntOrNull(),
                        kilometraje = kilometraje.toIntOrNull() ?: 0,
                        color = color,
                        tipo = tipo,
                        notas = notas
                    ) {
                        navController.navigate("clientDetail/$clientId") {
                            popUpTo("clientDetail/$clientId") { inclusive = true }
                        }
                    }

                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar moto")
            }

        }

        error?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, color = Color.Red)
        }
    }
}
