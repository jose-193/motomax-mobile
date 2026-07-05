import android.icu.text.NumberFormat
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import model.services.Service
import com.example.parcial_sebastiangranoblesardila.presentation.AppointmentCard
import com.example.parcial_sebastiangranoblesardila.viewmodel.UserViewModel
import kotlinx.coroutines.launch
import java.util.*
import model.domain.DashboardModule


@Composable
fun MainScreen(
    navController: NavController,
    userViewModel: UserViewModel
) {

    val user by userViewModel.user.collectAsState()

    LaunchedEffect(user) {
        if (user == null) {
            navController.navigate("login_route") {
                popUpTo(0)
            }
        }
    }
    val modules = listOf(
        DashboardModule("Inventario", "Repuestos y stock", "inventory_route", Icons.Default.Inventory),
        DashboardModule(
            "Movimientos",
            "Entradas y salidas",
            "movements",
            Icons.Default.SwapHoriz
        ),
        DashboardModule("Servicios", "Servicios disponibles", "services_route", Icons.Default.Build),
        DashboardModule("Motos", "Vehículos registrados", "motos_route", Icons.Default.TwoWheeler),
        DashboardModule("Clientes", "Directorio", "clients_route", Icons.Default.People),
        DashboardModule("Órdenes", "Órdenes de servicio", "service_orders", Icons.Default.Assignment),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        item {
            DashboardHeader(user?.name ?: "Usuario", user?.role ?: "ASESOR")
        }

        item {
            SectionTitle("Módulos")
        }

        item {

            ModulesGrid(modules) { route ->
                navController.navigate(route)
            }

        }
    }

}
@Composable
fun DashboardHeader(
    name: String,
    role: String
) {

    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE8E8ED)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFDC2626), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    name.first().uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(Modifier.width(16.dp))

            Column {

                Text(
                    "Bienvenido de nuevo",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp
                )

                Text(
                    name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Black

                )
            }

            Spacer(Modifier.weight(1f))

            RoleBadge(role)
        }
    }
}
@Composable
fun RoleBadge(role: String) {

    val bg = when (role) {
        "ADMINISTRADOR" -> Color(0xFFFFF1F1)
        "MECANICO" -> Color(0xFFF0FDF4)
        else -> Color(0xFFEFF6FF)
    }

    val textColor = when (role) {
        "ADMINISTRADOR" -> Color(0xFFDC2626)
        "MECANICO" -> Color(0xFF15803D)
        else -> Color(0xFF1D4ED8)
    }

    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            role,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
@Composable
fun SectionTitle(text: String) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(8.dp)
                .background(Color(0xFFDC2626), CircleShape)
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text.uppercase(),
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color.Black
        )
    }
}
@Composable
fun ModulesGrid(
    modules: List<DashboardModule>,
    onClick: (String) -> Unit
) {

    Column {

        modules.chunked(2).forEach { row ->

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                row.forEach { module ->

                    ModuleCard(
                        module = module,
                        modifier = Modifier.weight(1f),
                        onClick = { onClick(module.route) }
                    )

                }

                if (row.size == 1) Spacer(Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
@Composable
fun ModuleCard(
    module: DashboardModule,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    val interactionSource = remember { MutableInteractionSource() }

    Card(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) {
            onClick()
        },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE8E8ED)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFFFF1F1), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    module.icon,
                    contentDescription = null,
                    tint = Color(0xFFDC2626)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {

                Text(
                    module.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.Black
                )

                Text(
                    module.desc,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }

            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = Color(0xFF9CA3AF)
            )
        }
    }
}