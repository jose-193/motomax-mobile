package ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import model.Inventories.InventoryItem
import repository.InventoryRepository
import viewmodel.InventoryViewModel
import viewmodel.InventoryViewModelFactory
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
@Composable
fun InventoryScreen(
    navController: NavController
) {

    val context = LocalContext.current

    val factory = remember {
        val api = RetrofitInstance.getApiService(context)
        InventoryViewModelFactory(
            InventoryRepository(api)
        )
    }

    val viewModel: InventoryViewModel = viewModel(
        factory = factory
    )

    val items = viewModel.filteredInventory

    LaunchedEffect(Unit) {
        viewModel.loadInventory()
    }

    // resto de tu UI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ){

        Text(
            text = "Inventario",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = viewModel.search,
            onValueChange = { viewModel.search = it },
            label = { Text("Buscar producto") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {

            items(items) { item ->

                InventoryItemCard(
                    item = item,
                    onClick = {
                        navController.navigate("inventory_detail/${item.id}")
                    }
                )

            }

        }

    }

}

@Composable
fun InventoryItemCard(
    item: InventoryItem,
    onClick: () -> Unit
) {

    val stockColor = when {
        item.stock <= 0 -> Color.Red
        item.stock <= item.min_stock -> Color(0xFFFF9800)
        else -> Color(0xFF2E7D32)
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, Color(0xFFE8E8ED)),
        shape = RoundedCornerShape(16.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = item.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "ID: ${item.id} | ${item.barcode ?: "-"}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Text(
                text = "${item.brand ?: "-"} ${item.model ?: ""}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {

                AssistChip(
                    onClick = {},
                    label = {
                        Text("Stock: ${item.stock}")
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = stockColor.copy(alpha = 0.2f),
                        labelColor = stockColor
                    )
                )

                val purchase = item.purchase_price ?: 0
                val sale = item.sale_price ?: 0
                val profit = sale - purchase
                Text(
                    text = "Ganancia: $${profit.toInt()}",
                    color = if (profit >= 0) Color(0xFF2E7D32) else Color.Red
                )

            }

        }

    }

}