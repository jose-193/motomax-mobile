package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.parcial_sebastiangranoblesardila.viewmodel.ServiceViewModel
import ui.theme.RedMain

// 🎨 Design System básico
private val BackgroundColor = Color(0xFFF5F5F7)
private val BorderColor = Color(0xFFE8E8ED)
private val SecondaryTextColor = Color(0xFF6B7280)
private val PrimaryColor = Color(0xFF2563EB)

@Composable
fun ServicesScreen(
    navController: NavController,
    viewModel: ServiceViewModel = viewModel(),
    onServiceClick: (Int) -> Unit
) {

    val context = LocalContext.current
    val services by viewModel.services.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadServices(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .padding(16.dp)
    ) {

        ScreenHeader(title = "Servicios")
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { navController.navigate("create_service") },
            colors = ButtonDefaults.buttonColors(RedMain),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Crear servicio")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (services.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryColor)
            }
        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(services) { service ->
                    ServiceCard(
                        name = service.name,
                        description = service.description,
                        price = service.price,
                        onClick = { onServiceClick(service.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenHeader(title: String) {
    Text(
        text = title,
        fontSize = MaterialTheme.typography.headlineMedium.fontSize,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun ServiceCard(
    name: String,
    description: String?,
    price: Double,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
    ) {

        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {

            Text(
                text = name,
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description ?: "Sin descripción",
                color = SecondaryTextColor,
                fontSize = MaterialTheme.typography.bodySmall.fontSize
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "$$price",
                color = Color(0xFFDC2626),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}