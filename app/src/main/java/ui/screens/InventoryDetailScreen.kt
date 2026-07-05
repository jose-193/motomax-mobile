package ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.navigation.NavController

import viewmodel.InventoryViewModel
@Composable
fun InventoryDetailScreen(
    id: Int,
    viewModel: InventoryViewModel,
    navController: NavController
) {

    val item = viewModel.selectedItem
    val loading = viewModel.loadingDetail
    val error = viewModel.errorDetail

    LaunchedEffect(id) {
        viewModel.loadInventoryItem(id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7)) // 👈 mismo fondo que MainScreen
            .padding(20.dp)
    ) {

        if (loading) {
            CircularProgressIndicator()

        } else if (error != null) {

            Text(text = error, color = Color.Red)

        } else if (item != null) {

            // 🧠 HEADER
            Text(
                text = item.name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Text(
                text = "ID: ${item.id} • ${item.barcode ?: "Sin código"}",
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 🧱 SECCIONES
            DetailCard("Información general") {
                Text("Marca: ${item.brand ?: "-"}")
                Text("Modelo: ${item.model ?: "-"}")
                Text("Unidad: ${item.unit ?: "-"}")
            }

            DetailCard("Stock") {
                Text("Stock actual: ${item.stock}")
                Text("Stock mínimo: ${item.min_stock}")
            }

            val purchase = item.purchase_price ?: 0
            val sale = item.sale_price ?: 0
            val profit = sale - purchase

            DetailCard("Precios") {
                Text("Compra: $purchase")
                Text("Venta: $sale")

                Text(
                    text = "Ganancia: $profit",
                    color = if (profit >= 0) Color(0xFF15803D) else Color(0xFFDC2626),
                    fontWeight = FontWeight.SemiBold
                )
            }

            DetailCard("Descripción") {
                Text(item.description ?: "Sin descripción")
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🔥 BOTÓN
            Button(
                onClick = {
                    navController.navigate("inventoryEdit/${item.id}")
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626)
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Editar item")
            }
        }
    }
}
@Composable
fun DetailCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE8E8ED)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            content()
        }
    }
}