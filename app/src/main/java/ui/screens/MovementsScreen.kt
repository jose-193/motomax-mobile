package ui.screens

// Compose Core
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.interaction.MutableInteractionSource
// Layout
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

// UI
import androidx.compose.material3.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable

// Shapes & Styles
import androidx.compose.foundation.shape.RoundedCornerShape

// Graphics
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Lifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight

// Flow

// TU PROYECTO (ajusta paquetes si es necesario)
import ui.theme.BgMain
import ui.theme.BgCard
import ui.theme.Border
import ui.theme.RedMain

import model.Inventories.InventoryMovement
import viewmodel.MovementsViewModel



@Composable
fun MovementsScreen(viewModel: MovementsViewModel) {

    val movements by viewModel.movements.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()

    val entries by viewModel.entries.collectAsState()
    val exits by viewModel.exits.collectAsState()
    val adjustments by viewModel.adjustments.collectAsState()

    var search by remember { mutableStateOf("") }
    var clientFilter by remember { mutableStateOf("") }


    LaunchedEffect(Unit) {
        viewModel.loadMovements()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .padding(16.dp)
    ) {

        Header()

        Tabs(
            activeTab = activeTab,
            onTabChange = { viewModel.activeTab.value = it },
            entries = entries.size,
            exits = exits.size,
            adjustments = adjustments.size
        )

        Filters(
            search = search,
            onSearchChange = { search = it },
            client = clientFilter,
            onClientChange = { clientFilter = it },
            onClear = {
                search = ""
                clientFilter = ""
            },
            showClient = activeTab == "salidas"
        )

        val filtered = when (activeTab) {
            "entradas" -> entries
            "salidas" -> exits.filter {
                it.client?.name?.contains(clientFilter, true) ?: true
            }
            else -> adjustments
        }.filter {
            it.item?.name?.contains(search, true) ?: true
        }

        if (filtered.isEmpty()) {
            Text("No hay movimientos", color = Color.Gray)
        } else {
            LazyColumn {
                items(filtered) { movement ->
                    MovementItemCard(movement)
                }
            }
        }
    }
}
@Composable
fun Header() {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {

        Text(
            "Historial de Movimientos",
            color = Color.Black,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            "Control total de inventario",
            color = Color.Gray,
            fontSize = 14.sp
        )
    }
}

fun Modifier.noRippleClickable(
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit
): Modifier {
    return this.then(
        Modifier.clickable(
            indication = null,
            interactionSource = interactionSource
        ) {
            onClick()
        }
    )
}
@Composable
fun Tabs(
    activeTab: String,
    onTabChange: (String) -> Unit,
    entries: Int,
    exits: Int,
    adjustments: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        TabItem(
            "Entradas",
            entries,
            activeTab == "entradas",
            modifier = Modifier.weight(1f)
        ) {
            onTabChange("entradas")
        }

        TabItem(
            "Salidas",
            exits,
            activeTab == "salidas",
            modifier = Modifier.weight(1f)
        ) {
            onTabChange("salidas")
        }

        TabItem(
            "Ajustes",
            adjustments,
            activeTab == "ajustes",
            modifier = Modifier.weight(1f)
        ) {
            onTabChange("ajustes")
        }
    }
}

@Composable
fun TabItem(
    title: String,
    count: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .noRippleClickable(
                interactionSource = interactionSource,
                onClick = onClick
            )
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "$title ($count)",
            color = if (selected) RedMain else Color.DarkGray,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .height(2.dp)
                .fillMaxWidth()
                .background(if (selected) RedMain else Color.Transparent)
        )
    }
}

@Composable
fun Filters(
    search: String,
    onSearchChange: (String) -> Unit,
    client: String,
    onClientChange: (String) -> Unit,
    onClear: () -> Unit,
    showClient: Boolean
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {

        OutlinedTextField(
            value = search,
            onValueChange = onSearchChange,
            label = { Text("Buscar producto") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (showClient) {
            OutlinedTextField(
                value = client,
                onValueChange = onClientChange,
                label = { Text("Cliente") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        val interactionSource = remember { MutableInteractionSource() }

        Text(
            "Limpiar filtros",
            color = RedMain,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.noRippleClickable(
                interactionSource = interactionSource
            ) { onClear() }
        )
    }
}
fun formatMoney(value: Double?): String {
    return value?.let { "$${"%,.2f".format(it)}" } ?: "-"
}

fun formatDate(date: String): String {
    return date.take(10)
}
@Composable
fun MovementItemCard(m: InventoryMovement) {

    val isEntry = m.type == "entrada"
    val isExit = m.type == "salida"

    val quantityColor = when (m.type) {
        "entrada" -> Color(0xFF2E7D32) // verde elegante
        "salida" -> Color(0xFFC62828)  // rojo elegante
        else -> Color(0xFFF9A825)      // amarillo suave
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, Border, RoundedCornerShape(14.dp))
            .background(BgCard)
            .padding(14.dp)
    ) {

        Text(
            formatDate(m.created_at),
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            m.item?.name ?: "Sin producto",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            "${if (isExit) "-" else "+"}${m.quantity}",
            color = quantityColor,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        when (m.type) {
            "entrada" -> {
                Text("Compra: ${formatMoney(m.purchase_price)}", color = Color.DarkGray)
            }

            "salida" -> {
                Text("Venta: ${formatMoney(m.sale_price)}", color = Color.DarkGray)
                Text("Ganancia: ${formatMoney(m.profit)}", color = Color(0xFF2E7D32))
                Text("Cliente: ${m.client?.name ?: "-"}", color = Color.Gray)
            }

            "ajuste" -> {
                Text("Motivo: ${m.reason ?: "-"}", color = Color.Gray)
            }
        }
    }
}