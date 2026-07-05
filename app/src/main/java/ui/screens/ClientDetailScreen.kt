package ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import model.motos.MotoDto
import ui.theme.BgCard
import ui.theme.BgMain
import ui.theme.Border
import ui.theme.RedMain
import ui.theme.TextMain
import ui.theme.TextMuted
import viewmodel.ClientDetailViewModel
import ui.components.InfoRow
import ui.components.MotoItem

@Composable
fun ClientDetailScreen(
    id: Int,
    viewModel: ClientDetailViewModel,
    navController: NavController
) {

    val client = viewModel.client

    LaunchedEffect(id) {
        viewModel.loadClient(id)
    }

    if (client == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgMain),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = RedMain)
        }
        return
    }

    val c = client ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            ClientHeader(c.name, c.id, navController)
        }

        item {
            ClientInfoCard(c)
        }

        item {
            SectionTitle("Motos registradas (${c.motos.size})")
        }

        if (c.motos.isEmpty()) {

            item {
                EmptyState("Este cliente no tiene motos registradas")
            }

        } else {

            items(c.motos) { moto ->
                MotoItem(moto) {
                    navController.navigate("moto_detail/${moto.id}")
                }
            }
        }
    }
}
@Composable
private fun ClientHeader(
    name: String,
    clientId: Int,
    navController: NavController
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

        Text(
            text = name,
            color = TextMain,
            fontWeight = FontWeight.Bold,
            fontSize = MaterialTheme.typography.headlineMedium.fontSize
        )

        Text(
            "Detalle del cliente",
            color = TextMuted,
            fontSize = MaterialTheme.typography.bodySmall.fontSize
        )

        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ){
            OutlinedButton(
                onClick = { navController.navigate("clients_route") }
            ) {
                Text("Volver")
            }

            Button(
                onClick = {
                    navController.navigate("moto_create/$clientId")
                },
                colors = ButtonDefaults.buttonColors(containerColor = RedMain)
            ) {
                Text("Registrar moto")
            }
        }
    }
}
@Composable
private fun ClientInfoCard(c: model.clients.ClientDetail) {

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Border, RoundedCornerShape(12.dp))
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text("Información", fontWeight = FontWeight.SemiBold, color = TextMain)

            InfoRow("Teléfono", c.phone)
            InfoRow("Email", c.email)
            InfoRow("Registrado", c.created_at)
        }
    }
}
@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = TextMain,
        fontWeight = FontWeight.SemiBold,
        fontSize = MaterialTheme.typography.titleMedium.fontSize
    )
}
@Composable
private fun EmptyState(text: String) {

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = TextMuted)
        }
    }
}
