package ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import model.serviceorders.*
import model.services.InspectionValueDto
import viewmodel.OrderDetailViewModel
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draw.clip
import ui.theme.*

@Composable
fun OrderDetailScreen(
    viewModel: OrderDetailViewModel,
    onBack: () -> Unit
) {
    val order = viewModel.order
    val isLoading = viewModel.isLoading

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize().background(BgMain),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Blue)
        }
        return
    }

    order?.let { orderData ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgMain)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Header(orderData.id, onBack)
            InfoCard(orderData, viewModel)
            TotalCard(orderData)

            orderData.problem_description?.let {
                DescriptionCard(it)
            }

            if (!orderData.services.isNullOrEmpty()) {
                ServicesCard(orderData.services!!)
            }

            if (!orderData.inspection_values.isNullOrEmpty()) {
                InspectionCard(orderData.inspection_values!!)
            }

            if (!orderData.images.isNullOrEmpty()) {
                ImagesCard(orderData.images!!)
            }
        }
    }
}

@Composable
private fun Header(orderId: Int, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Orden #$orderId",
                color = TextMain,
                fontWeight = FontWeight.Bold,
                fontSize = MaterialTheme.typography.headlineSmall.fontSize
            )
            Text(
                text = "Detalle de la orden",
                color = TextMuted,
                fontSize = MaterialTheme.typography.bodySmall.fontSize
            )
        }

        TextButton(onClick = onBack) {
            Text("Volver", color = RedMain)
        }
    }
}

@Composable
private fun InfoCard(
    order: ServiceOrderResponse,
    viewModel: OrderDetailViewModel
){
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        modifier = Modifier.fillMaxWidth().border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text("Información", fontWeight = FontWeight.SemiBold, color = TextMain)

            InfoRow("Cliente", order.client?.name)
            InfoRow("Teléfono", order.client?.phone)
            InfoRow("Email", order.client?.email)

            InfoRow("Moto", order.moto?.placa)
            InfoRow("Marca", order.moto?.marca)
            InfoRow("Modelo", order.moto?.modelo)
            InfoRow("Año", order.moto?.anio?.toString())
            InfoRow("Kilometraje", order.moto?.kilometraje?.toString())

            InfoRow("Mecánico", order.mechanic?.name ?: "No asignado")

            InfoRow("Ingreso", order.entry_date)
            InfoRow("Compromiso", order.commitment_date)

            Column {
                Text("Estado", color = TextMuted)
                Spacer(Modifier.height(6.dp))
                DropdownMenuStatus(order.status) {
                    viewModel.changeStatus(it)
                }
            }
        }
    }
}

@Composable
private fun TotalCard(order: ServiceOrderResponse) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        modifier = Modifier.fillMaxWidth().border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(16.dp)) {

            Text("Resumen", fontWeight = FontWeight.SemiBold)

            Spacer(Modifier.height(12.dp))

            InfoRow("Mano de obra", "$${order.labor_cost}")
            InfoRow("Repuestos", "$${order.parts_cost}")

            Divider(Modifier.padding(vertical = 10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total", fontWeight = FontWeight.Bold)

                Text(
                    "$${order.total_cost}",
                    color = RedMain,
                    fontWeight = FontWeight.Bold,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize
                )
            }
        }
    }
}

@Composable
private fun DescriptionCard(text: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        modifier = Modifier.fillMaxWidth().border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Descripción", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(text, color = TextMuted)
        }
    }
}

@Composable
private fun ServicesCard(services: List<ServiceOrderItemDto>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        modifier = Modifier.fillMaxWidth().border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(16.dp)) {

            Text("Servicios", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            services.forEachIndexed { index, service ->
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(service.name, fontWeight = FontWeight.SemiBold)

                            if (!service.description.isNullOrEmpty()) {
                                Text(
                                    service.description,
                                    color = TextMuted,
                                    fontSize = MaterialTheme.typography.bodySmall.fontSize
                                )
                            }
                        }

                        Text(
                            "$${service.pivot?.price_at_moment}",
                            color = RedMain,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (index != services.lastIndex) {
                        Divider(Modifier.padding(top = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectionCard(items: List<InspectionValueDto>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        modifier = Modifier.fillMaxWidth().border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(16.dp)) {

            Text("Inspección", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            items.forEach { inspection ->

                val isOk = inspection.value == 1

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .background(
                            if (isOk) BlueLight else RedLight,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp)
                ) {

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            inspection.item?.name ?: "Item",
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = if (isOk) "✔" else "✘",
                            color = if (isOk) Blue else RedMain,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    inspection.observaciones?.let {
                        Text(
                            it,
                            color = TextMuted,
                            fontSize = MaterialTheme.typography.bodySmall.fontSize
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImagesCard(images: List<ImageDto>) {
    var selectedImage by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        modifier = Modifier.fillMaxWidth().border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {
        Column(Modifier.padding(16.dp)) {

            Text("Imágenes", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(images) { img ->
                    val interactionSource = remember { MutableInteractionSource() }

                    AsyncImage(
                        model = img.path,
                        contentDescription = null,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Border, RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                selectedImage = img.path
                            }
                    )
                }
            }

            selectedImage?.let { image ->
                Dialog(onDismissRequest = { selectedImage = null }) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(BgMain),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = image,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                                .clickable { selectedImage = null }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DropdownMenuStatus(current: String, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(current)
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("en_proceso", "en_espera", "finalizada").forEach {
                DropdownMenuItem(
                    text = { Text(it) },
                    onClick = {
                        onChange(it)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMuted)

        Text(
            value ?: "—",
            color = TextMain,
            fontWeight = FontWeight.SemiBold
        )
    }
}