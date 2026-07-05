package ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import model.serviceorders.OrderService
import model.serviceorders.ServiceOrder
import model.serviceorders.ServiceOrderResponse
import repository.MotoRepository
import viewmodel.MotoDetailViewModel
import viewmodel.MotoDetailViewModelFactory

@Composable
fun MotoDetailScreen(
    motoId: Int
) {

    val context = LocalContext.current

    val viewModel: MotoDetailViewModel = viewModel(
        factory = MotoDetailViewModelFactory(
            MotoRepository(
                RetrofitInstance.getApiService(context)
            )
        )
    )

    val moto by viewModel.moto.observeAsState()
    val isLoading by viewModel.isLoading.observeAsState(false)
    val error by viewModel.error.observeAsState()

    LaunchedEffect(motoId) {
        viewModel.loadMoto(motoId)
    }

    when {
        isLoading -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        error != null -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(error ?: "", color = Color.Red)
        }

        moto != null -> {

            val m = moto!!  // 🔥 evitamos usar !! por todos lados

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F7))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                item {
                    Text("${m.marca} ${m.modelo}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(m.placa, fontSize = 13.sp, color = Color(0xFF6B7280))
                }

                item {
                    DetailCard("Datos de la moto") {
                        Text("Placa: ${m.placa}")
                        Text("Año: ${m.anio ?: "-"}")
                        Text("Kilometraje: ${m.kilometraje} km")
                        Text("Tipo: ${m.tipo ?: "-"}")
                        Text("Color: ${m.color ?: "-"}")
                    }
                }

                item {
                    DetailCard("Cliente") {
                        Text("Nombre: ${m.client?.name ?: "-"}")
                        Text("Teléfono: ${m.client?.phone ?: "-"}")
                    }
                }

                item {
                    Text(
                        "Historial de servicios",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                items(m.service_orders ?: emptyList()) { order ->
                    ServiceOrderItem(order)
                }
            }
        }
    }
}


@Composable
fun ServiceOrderItem(order: ServiceOrderResponse) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE8E8ED)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(modifier = Modifier.padding(14.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Orden #${order.id}",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "$${order.total_cost}",
                    color = Color(0xFF15803D),
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Estado: ${order.status}",
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )

            Spacer(modifier = Modifier.height(8.dp))

            order.services?.forEach { service ->
                Text(
                    "• ${service.name}",
                    fontSize = 12.sp,
                    color = Color(0xFF374151)
                )
            }
        }
    }
}