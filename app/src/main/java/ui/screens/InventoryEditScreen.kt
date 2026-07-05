package ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

import androidx.navigation.NavController

import viewmodel.InventoryViewModel

@Composable
fun InventoryEditScreen(
    viewModel: InventoryViewModel,
    itemId: Int,
    navController: NavController
) {

    val item = viewModel.selectedItem

    var name by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }

    var purchasePrice by remember { mutableStateOf("") }
    var salePrice by remember { mutableStateOf("") }
    var minStock by remember { mutableStateOf("") }

    var isActive by remember { mutableStateOf(true) }

    LaunchedEffect(itemId) {
        viewModel.loadInventoryItem(itemId)
    }

    LaunchedEffect(item) {
        item?.let {
            name = it.name
            barcode = it.barcode ?: ""
            description = it.description ?: ""
            brand = it.brand ?: ""
            model = it.model ?: ""
            unit = it.unit ?: ""
            purchasePrice = it.purchase_price?.toString() ?: ""
            salePrice = it.sale_price?.toString() ?: ""
            minStock = it.min_stock.toString()
            isActive = it.is_active == 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7)) // 👈 igual que tus otras vistas
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Text(
            "Editar Item",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // -----------------------------
        // INFORMACIÓN GENERAL
        // -----------------------------


            Column(modifier = Modifier.padding(16.dp) ) {

                FormCard("Información General") {

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("Código de barras") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }


        Spacer(modifier = Modifier.height(16.dp))

        // -----------------------------
        // DETALLES
        // -----------------------------


            Column(modifier = Modifier.padding(16.dp)) {

                FormCard("Detalles") {

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                        OutlinedTextField(
                            value = brand,
                            onValueChange = { brand = it },
                            label = { Text("Marca") },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("Modelo") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unidad") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Text("Activo", color = Color(0xFF6B7280))

                        Spacer(modifier = Modifier.width(8.dp))

                        Switch(
                            checked = isActive,
                            onCheckedChange = { isActive = it }
                        )
                    }
                }
            }


        Spacer(modifier = Modifier.height(16.dp))

        // -----------------------------
        // PRECIOS
        // -----------------------------


            Column(modifier = Modifier.padding(16.dp)) {

                FormCard("Precios y Stock") {

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                        OutlinedTextField(
                            value = purchasePrice,
                            onValueChange = { purchasePrice = it },
                            label = { Text("Compra") },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = salePrice,
                            onValueChange = { salePrice = it },
                            label = { Text("Venta") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = minStock,
                        onValueChange = { minStock = it },
                        label = { Text("Stock mínimo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }


        Spacer(modifier = Modifier.height(20.dp))

        // -----------------------------
        // BOTONES
        // -----------------------------
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Button(
                onClick = {
                    item?.let {
                        val updated = it.copy(
                            name = name,
                            barcode = barcode,
                            description = description,
                            brand = brand,
                            model = model,
                            unit = unit,
                            purchase_price = purchasePrice.toIntOrNull(),
                            sale_price = salePrice.toIntOrNull(),
                            min_stock = minStock.toIntOrNull() ?: 0,
                            is_active = if (isActive) 1 else 0,
                            category_id = it.category?.id
                        )

                        viewModel.updateInventoryItem(itemId, updated)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626)
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Guardar")
            }

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cancelar")
            }
        }
    }
}
@Composable
fun FormCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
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

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}