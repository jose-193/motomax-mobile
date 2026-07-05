package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import viewmodel.ServiceOrderViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import repository.ServiceOrderRepository
import viewmodel.ServiceOrderViewModelFactory
import androidx.compose.ui.Alignment
import ui.components.ScreenHeader

import ui.theme.*

@Composable
fun ServiceOrderScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val viewModel: ServiceOrderViewModel = viewModel(
        factory = ServiceOrderViewModelFactory(
            ServiceOrderRepository(
                RetrofitInstance.getApiService(context)
            )
        )
    )

    val orders by viewModel.orders.collectAsState()
    val loading by viewModel.loading.collectAsState()

    var currentTab by remember { mutableStateOf("activas") }

    LaunchedEffect(Unit) {
        viewModel.loadOrders()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .padding(16.dp)
    ) {

        ScreenHeader("Órdenes de servicio")

        Spacer(Modifier.height(16.dp))

        Tabs(currentTab = currentTab, onTabChange = { currentTab = it })

        Spacer(Modifier.height(16.dp))

        if (loading) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Blue)
            }

        } else {

            val filtered = orders.filter {
                if (currentTab == "historial")
                    it.status == "finalizada"
                else
                    it.status != "finalizada"
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered) { order ->
                    OrderCard(
                        orderId = order.id,
                        clientName = order.client?.name,
                        motoPlaca = order.moto?.placa,
                        status = order.status,
                        total = order.total_cost,
                        onClick = {
                            navController.navigate("order_detail/${order.id}")
                        }
                    )
                }
            }
        }
    }
}



@Composable
private fun Tabs(
    currentTab: String,
    onTabChange: (String) -> Unit
) {

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

        TabButton(
            text = "Activas",
            selected = currentTab == "activas",
            onClick = { onTabChange("activas") },

        )

        TabButton(
            text = "Historial",
            selected = currentTab == "historial",
            onClick = { onTabChange("historial") }
        )
    }
}

@Composable
private fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    val bg = if (selected) BlueLight else BgCard
    val textColor = if (selected) Blue else TextMuted

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier
            .border(1.dp, Border, RoundedCornerShape(50))
    ) {
        Text(
            text = text,
            color = textColor,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun OrderCard(
    orderId: Int,
    clientName: String?,
    motoPlaca: String?,
    status: String,
    total: Double,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                text = "Cliente: ${clientName ?: "—"}",
                color = TextMain,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Orden #$orderId",

                color = TextMuted
            )

            Text(
                text = "Moto: ${motoPlaca ?: "—"}",
                color = TextMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                StatusChip(status)

                Text(
                    text = "$$total",
                    color = RedMain,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {

    val (bg, color) = when (status) {
        "finalizada" -> RedLight to RedMain
        "en_proceso" -> OrangeLight to Orange
        else -> BlueLight to Blue
    }

    Card(
        shape = RoundedCornerShape(50),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Text(
            text = status,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontWeight = FontWeight.SemiBold
        )
    }
}