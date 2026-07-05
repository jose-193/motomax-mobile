package ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import model.clients.ClientDto
import viewmodel.ClientViewModel

@Composable
fun ClientScreen(
    navController: NavController,
    viewModel: ClientViewModel = viewModel()
) {

    val clients = viewModel.clients

    LaunchedEffect(Unit) {
        viewModel.loadClients()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .padding(20.dp)
    ) {

        // HEADER
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {

            Column {
                Text(
                    text = "Clientes",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${clients.size} registrados",
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280)
                )
            }

            FloatingActionButton(
                onClick = { navController.navigate("client_create") },
                containerColor = Color(0xFFDC2626)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Crear cliente")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(clients) { client ->

                ClientItem(
                    client = client,
                    onView = {
                        navController.navigate("clientDetail/${client.id}")
                    },
                    onDelete = {
                        viewModel.deleteClient(client.id)
                    }
                )

            }
        }
    }
}

@Composable
fun ClientItem(
    client: ClientDto,
    onView: () -> Unit,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE8E8ED)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // NOMBRE
            Text(
                text = client.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            // INFO
            Text(
                "Tel: ${client.phone ?: "-"}",
                fontSize = 13.sp,
                color = Color(0xFF6B7280)
            )

            Text(
                "Email: ${client.email ?: "-"}",
                fontSize = 13.sp,
                color = Color(0xFF6B7280)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // BOTONES
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(
                    onClick = onView,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ver")
                }

                Button(
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626)
                    )
                ) {
                    Text("Eliminar")
                }
            }
        }
    }
}