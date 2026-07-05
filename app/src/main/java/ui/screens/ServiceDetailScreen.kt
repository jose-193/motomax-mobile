package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import viewmodel.ServiceDetailViewModel

import ui.theme.*
import model.services.Service

@Composable
fun ServiceDetailScreen(
    id: Int,
    navController: NavController,
    viewModel: ServiceDetailViewModel = viewModel()
) {

    val context = LocalContext.current

    val service by viewModel.service.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadService(id)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .padding(16.dp)
    ) {

        when {
            loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Blue
                )
            }

            error != null -> {
                ErrorState(message = error ?: "Error desconocido")
            }

            service != null -> {
                ServiceDetailContent(
                    service = service!!,
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun InfoCard(label: String, value: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = label,
                color = TextMuted,
                fontSize = MaterialTheme.typography.labelMedium.fontSize
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                color = TextMain,
                fontWeight = FontWeight.SemiBold,
                fontSize = MaterialTheme.typography.bodyMedium.fontSize
            )
        }
    }
}

@Composable
private fun ServiceDetailContent(
    service: Service,
    navController: NavController,
    viewModel: ServiceDetailViewModel
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // 🧾 Header Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = BgCard),
            elevation = CardDefaults.cardElevation(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Border, RoundedCornerShape(12.dp))
        ) {

            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    text = service.name,
                    color = TextMain,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.headlineMedium.fontSize
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$${service.price}",
                    color = Blue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 📋 Info Cards
        InfoCard(
            label = "Categoría",
            value = service.category.name
        )

        InfoCard(
            label = "Duración",
            value = service.estimated_time ?: "—"
        )

        // 📝 Description Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = BgCard),
            elevation = CardDefaults.cardElevation(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Border, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    text = "Descripción",
                    color = TextMain,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = MaterialTheme.typography.titleMedium.fontSize
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = service.description ?: "Sin descripción",
                    color = TextMuted,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize
                )
            }
        }

        // 🟢 Estado
        StatusChip(isActive = service.is_active == 1)


        var showDialog by remember { mutableStateOf(false) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // ✏️ EDITAR
            Button(
                onClick = {
                    navController.navigate("edit_service/${service.id}")
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Editar")
            }

            // 🗑️ ELIMINAR
            Button(
                onClick = { showDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = RedMain),
                modifier = Modifier.weight(1f)
            ) {
                Text("Eliminar")
            }
        }
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Eliminar servicio") },
                text = { Text("¿Seguro que quieres eliminar este servicio?") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDialog = false
                            viewModel.deleteService(service.id) {
                                navController.popBackStack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedMain)
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }

}

@Composable
private fun StatusChip(isActive: Boolean) {

    val text = if (isActive) "Activo" else "Inactivo"
    val bgColor = if (isActive) GreenLight else RedLight
    val textColor = if (isActive) Green else RedMain

    Card(
        shape = RoundedCornerShape(50),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.wrapContentWidth()
    ) {
        Text(
            text = text,
            color = textColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ErrorState(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = RedMain
        )
    }
}