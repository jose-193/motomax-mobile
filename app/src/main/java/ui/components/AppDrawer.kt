package ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.example.parcial_sebastiangranoblesardila.viewmodel.UserViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// ─── Colors ──────────────────────────────────────────────────────────────────
private val Red       = Color(0xFFDC2626)
private val RedLight  = Color(0xFFFFF1F1)
private val RedMid    = Color(0xFFFECACA)
private val Surface   = Color(0xFFFFFFFF)
private val Bg        = Color(0xFFF5F5F7)
private val Border    = Color(0xFFE4E4E9)
private val TextMain  = Color(0xFF111118)
private val TextSec   = Color(0xFF6B7280)
private val TextMuted = Color(0xFF9CA3AF)
private val Dark      = Color(0xFF1A1D27)
private val Warning   = Color(0xFFC2410C)

// ─── Data classes ─────────────────────────────────────────────────────────────
data class ModuleCard(
    val title: String,
    val desc: String,
    val route: String,
    val icon: ImageVector,
    val module: String? = null
)

data class StatItem(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val theme: StatTheme
)

enum class StatTheme { RED, DARK, WARNING, LIGHT }

// =============================================================================
// APP DRAWER
// =============================================================================
@Composable
fun AppDrawer(
    navController: NavController,
    userViewModel: UserViewModel,
    drawerState: DrawerState,
    scope: CoroutineScope
) {
    val user by userViewModel.user.collectAsState()
    val myRed = Color(0xFFD32F2F)

    ModalDrawerSheet(
        drawerContainerColor = Color.White
    ) {

            Column(modifier = Modifier.fillMaxSize()) {

                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(myRed)
                        .padding(24.dp)
                ) {
                    Column {
                        Icon(
                            Icons.Default.TwoWheeler,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            "MOTOMAX RACING",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                NavigationDrawerItem(
                    label = { Text("Home") },
                    selected = false,
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = Color.White,
                        selectedContainerColor = Color.White
                    ),
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home"
                        )
                    },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("main_route")
                    }
                )

                if (user?.role == "ADMINISTRADOR" || user?.role == "ASESOR") {

                    DrawerItem(
                        "Agendar Cita Taller",
                        Icons.Default.Build,
                        "appointment_route",
                        navController,
                        drawerState,
                        scope
                    )

                    DrawerItem(
                        "Inventario",
                        Icons.Default.Inventory,
                        "inventory_route",
                        navController,
                        drawerState,
                        scope
                    )

                    DrawerItem(
                        "Movimientos",
                        Icons.Default.SwapHoriz,
                        "movements",
                        navController,
                        drawerState,
                        scope
                    )

                    DrawerItem(
                        "Motos",
                        Icons.Default.TwoWheeler,
                        "motos_route",
                        navController,
                        drawerState,
                        scope
                    )

                    DrawerItem(
                        "Clientes",
                        Icons.Default.People,
                        "clients_route",
                        navController,
                        drawerState,
                        scope
                    )

                    DrawerItem(
                        "Servicios",
                        Icons.Default.BuildCircle,
                        "services_route",
                        navController,
                        drawerState,
                        scope
                    )

                    DrawerItem(
                        "Ordenes de Servicio",
                        Icons.Default.AddCircle,
                        "service_orders",
                        navController,
                        drawerState,
                        scope
                    )
                }

                Spacer(Modifier.weight(1f))

                NavigationDrawerItem(
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = Color.White,
                        selectedContainerColor = Color.White
                    ),
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            null,
                            tint = myRed
                        )
                    },
                    label = { Text("Cerrar Sesión", color = myRed) },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            userViewModel.logout()
                            navController.navigate("login_route") {
                                popUpTo(0)
                            }
                        }
                    }
                )
            }

    }
}

@Composable
fun DrawerItem(
    title: String,
    icon: ImageVector,
    route: String,
    navController: NavController,
    drawerState: DrawerState,
    scope: CoroutineScope
) {
    NavigationDrawerItem(
        icon = { Icon(icon, null) },
        label = { Text(title) },
        selected = false,
        colors = NavigationDrawerItemDefaults.colors(
            unselectedContainerColor = Color.White,
            selectedContainerColor = Color.White
        ),
        onClick = {
            scope.launch {
                drawerState.close()
                navController.navigate(route)
            }
        }
    )
}

// =============================================================================
// HOME SCREEN
// =============================================================================
@Composable
fun HomeScreen(
    navController: NavController,
    userViewModel: UserViewModel
) {
    val user by userViewModel.user.collectAsState()

    val role         = user?.role ?: "INVITADO"
    val nameInitial  = (user?.name ?: "U").first().uppercaseChar().toString()
    val userName     = user?.name ?: "Usuario"

    val stats = listOf(
        StatItem("Motos registradas", "124", Icons.Default.TwoWheeler, StatTheme.RED),
        StatItem("Clientes",          "86",  Icons.Default.People,     StatTheme.DARK),
        StatItem("Repuestos bajos",   "12",  Icons.Default.Inventory,  StatTheme.WARNING),
        StatItem("Servicios activos", "9",   Icons.Default.Settings,   StatTheme.LIGHT),
    )

    val allCards = listOf(
        ModuleCard("Inventario",   "Repuestos y stock",          "inventory_route",  Icons.Default.Inventory,      "inventario"),
        ModuleCard("Servicios",    "En proceso y terminados",    "services_route",   Icons.Default.BuildCircle,    "servicios"),
        ModuleCard("Movimientos",  "Kardex de entradas/salidas", "movements",        Icons.Default.SwapHoriz,      "inventario"),
        ModuleCard("Motos",        "Historial de vehículos",     "motos_route",      Icons.Default.TwoWheeler),
        ModuleCard("Clientes",     "Directorio de contacto",     "clients_route",    Icons.Default.People),
        ModuleCard("Nueva Orden",  "Registrar ingreso",          "service_orders",   Icons.Default.AddCircle,      "servicios"),
        ModuleCard("Perfil",       "Ajustes de cuenta",          "profile_route",    Icons.Default.ManageAccounts),
    )

    val filteredCards = remember(role) {
        if (role == "ADMINISTRADOR") allCards
        else allCards.filter { card ->
            if (role == "MECANICO" && card.module == "inventario") return@filter false
            if (role == "ASESOR"   && card.module == "servicios")  return@filter false
            true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        HomeHeaderCard(nameInitial = nameInitial, userName = userName, role = role)
        HomeStatsSection(stats = stats)
        HomeModulesSection(cards = filteredCards, onCardClick = { navController.navigate(it) })
    }
}

// ─── Header Card ─────────────────────────────────────────────────────────────
@Composable
private fun HomeHeaderCard(nameInitial: String, userName: String, role: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Surface,
        border = BorderStroke(1.dp, Border),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Red),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nameInitial,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(
                        text = "Bienvenido de nuevo",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = userName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                HomeRoleBadge(role = role)
                Spacer(Modifier.height(4.dp))
                Text(text = "Panel de control", fontSize = 11.sp, color = TextMuted)
            }
        }
    }
}

@Composable
private fun HomeRoleBadge(role: String) {
    val (bg, fg) = when (role.uppercase()) {
        "ADMINISTRADOR" -> RedLight to Red
        "MECANICO"      -> Color(0xFFF0FDF4) to Color(0xFF15803D)
        "ASESOR"        -> Color(0xFFEFF6FF) to Color(0xFF1D4ED8)
        else            -> Color(0xFFF3F4F6) to TextSec
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = role,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            letterSpacing = 0.8.sp
        )
    }
}

// ─── Stats Section ────────────────────────────────────────────────────────────
@Composable
private fun HomeStatsSection(stats: List<StatItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeStatCard(item = stats[0], modifier = Modifier.weight(1f))
            HomeStatCard(item = stats[1], modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeStatCard(item = stats[2], modifier = Modifier.weight(1f))
            HomeStatCard(item = stats[3], modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun HomeStatCard(item: StatItem, modifier: Modifier = Modifier) {
    val (bgColor, contentColor, iconBg) = when (item.theme) {
        StatTheme.RED     -> Triple(Red,     Color.White, Color.White.copy(alpha = 0.18f))
        StatTheme.DARK    -> Triple(Dark,    Color.White, Color.White.copy(alpha = 0.18f))
        StatTheme.WARNING -> Triple(Warning, Color.White, Color.White.copy(alpha = 0.18f))
        StatTheme.LIGHT   -> Triple(Surface, TextMain,    RedLight)
    }
    val borderColor = if (item.theme == StatTheme.LIGHT) Border else Color.Transparent

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        // Decorative bg icon
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 8.dp, y = 8.dp)
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = if (item.theme == StatTheme.LIGHT)
                    Red.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.08f),
                modifier = Modifier.size(64.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = if (item.theme == StatTheme.LIGHT) Red else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = item.value,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    lineHeight = 28.sp
                )
                Text(
                    text = item.label,
                    fontSize = 12.sp,
                    color = if (item.theme == StatTheme.LIGHT) TextSec
                    else contentColor.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─── Modules Section ──────────────────────────────────────────────────────────
@Composable
private fun HomeModulesSection(cards: List<ModuleCard>, onCardClick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Red)
            )
            Text(
                text = "MÓDULOS",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMain,
                letterSpacing = 0.7.sp
            )
        }

        cards.forEach { card ->
            HomeModuleCardItem(card = card, onClick = { onCardClick(card.route) })
        }
    }
}

@Composable
private fun HomeModuleCardItem(card: ModuleCard, onClick: () -> Unit) {
    var pressed by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Surface,
        border = BorderStroke(1.5.dp, if (pressed) Red else Border),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(RedLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = card.icon,
                    contentDescription = null,
                    tint = Red,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMain
                )
                Text(
                    text = card.desc,
                    fontSize = 12.sp,
                    color = TextSec
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}