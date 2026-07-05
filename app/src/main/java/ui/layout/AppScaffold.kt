package ui.layout

import MainScreen
import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import com.example.parcial_sebastiangranoblesardila.presentation.*
import com.example.parcial_sebastiangranoblesardila.viewmodel.UserViewModel
import com.example.parcial_sebastiangranoblesardila.viewmodel.UserViewModelFactory
import kotlinx.coroutines.launch
import repository.ClientRepository
import repository.InventoryMovementRepository
import repository.InventoryRepository
import repository.ServiceOrderRepository
import repository.ServiceRepository
import ui.clients.ClientCreateScreen
import ui.components.AppDrawer
import ui.screens.*
import viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    navController: NavHostController,
    userViewModel: UserViewModel
) {

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val myRed = Color(0xFFD32F2F)

    // Rutas donde SI queremos el Drawer y TopBar
    val protectedRoutes = listOf(
        "main_route",
        "appointment_route",
        "inventory_route",
        "inventory_detail/{id}",
        "inventoryEdit/{id}",
        "motos_route",
        "moto_detail/{id}",
        "moto_create/{clientId}",
        "clients_route",
        "clientDetail/{id}",
        "client_create",
        "services_route",
        "service_detail/{id}",
        "service_orders",
        "order_detail/{orderId}",
        "movements",
        "create_service"
    )

    // Observamos la ruta actual
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Mostramos Drawer solo en rutas protegidas
    val showDrawer = protectedRoutes.any { route ->
        currentRoute?.startsWith(route.substringBefore("/{")) == true
    }

    if (showDrawer) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                AppDrawer(
                    navController = navController,
                    userViewModel = userViewModel,
                    drawerState = drawerState,
                    scope = scope
                )
            }
        ) {
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "MOTOMAX RACING",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, null, tint = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = myRed)
                    )
                }
            ) { padding ->
                AppNavHost(navController, userViewModel, Modifier.padding(padding))
            }
        }
    } else {
        // Pantallas sin Drawer ni TopBar
        AppNavHost(navController, userViewModel, Modifier)
    }
}

@Composable
fun AppNavHost(navController: NavHostController, userViewModel: UserViewModel, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = "splash_route",
        modifier = modifier
    ) {
        // Splash y Login/Register/Recover (sin Drawer)
        composable("splash_route") {
            SplashScreen(navController, userViewModel, LocalContext.current)
        }
        composable("login_route") { LoginScreen(navController, userViewModel) }
        composable("register_route") { RegisterScreen(navController, userViewModel) }
        composable("recover_password_route") { RecuperarContraseñaScreen(navController, userViewModel) }

        // Pantallas protegidas
        composable("main_route") { MainScreen(navController, userViewModel) }
        composable("appointment_route") { AppointmentScreen(navController, userViewModel) }
        composable("inventory_route") { InventoryScreen(navController) }
        composable("inventory_detail/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 0
            val context = LocalContext.current
            val factory = remember { InventoryViewModelFactory(InventoryRepository(RetrofitInstance.getApiService(context))) }
            val viewModel: InventoryViewModel = viewModel(factory = factory)
            InventoryDetailScreen(id, viewModel, navController)
        }
        composable("inventoryEdit/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 0
            val context = LocalContext.current
            val factory = remember { InventoryViewModelFactory(InventoryRepository(RetrofitInstance.getApiService(context))) }
            val viewModel: InventoryViewModel = viewModel(factory = factory)
            InventoryEditScreen(viewModel, id, navController)
        }
        composable("motos_route") { MotosScreen(navController) }
        composable("moto_detail/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 0
            MotoDetailScreen(id)
        }
        composable("moto_create/{clientId}") { backStackEntry ->
            val clientId = backStackEntry.arguments?.getString("clientId")?.toInt() ?: 0
            MotoCreateScreen(clientId, navController)
        }
        composable("clients_route") {
            val context = LocalContext.current
            val viewModel: ClientViewModel = viewModel(factory = ClientViewModelFactory(ClientRepository(RetrofitInstance.getApiService(context))))
            ClientScreen(navController, viewModel)
        }
        composable("clientDetail/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 0
            val context = LocalContext.current
            val viewModel: ClientDetailViewModel = viewModel(factory = ClientDetailViewModelFactory(ClientRepository(RetrofitInstance.getApiService(context))))
            ClientDetailScreen(id, viewModel, navController)
        }
        composable("client_create") {
            val context = LocalContext.current
            val viewModel: ClientCreateViewModel = viewModel(factory = ClientCreateViewModelFactory(ClientRepository(RetrofitInstance.getApiService(context))))
            ClientCreateScreen(navController, viewModel)
        }
        composable("services_route") {
            ServicesScreen(navController) { serviceId -> navController.navigate("service_detail/$serviceId") }
        }
        composable("service_detail/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 0
            val context = LocalContext.current
            val viewModel: ServiceDetailViewModel = viewModel(factory = ServiceDetailViewModelFactory(ServiceRepository(RetrofitInstance.getApiService(context))))
            ServiceDetailScreen(
                id = id,
                navController = navController,
                viewModel = viewModel
            )
        }
        composable("service_orders") { ServiceOrderScreen(navController) }
        composable("order_detail/{orderId}") { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")?.toInt() ?: 0
            val context = LocalContext.current
            val repo = ServiceOrderRepository(RetrofitInstance.getApiService(context))

            val viewModel: OrderDetailViewModel = viewModel(
                factory = OrderDetailViewModelFactory(repo, orderId)
            )

            OrderDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() } // esto es lo que espera la pantalla
            )
        }
        composable("movements") {
            val context = LocalContext.current

            val api = RetrofitInstance.getApiService(context)
            val repository = InventoryMovementRepository(api)

            val viewModel: MovementsViewModel = viewModel(
                factory = MovementsViewModelFactory(repository)
            )

            MovementsScreen(viewModel)
        }
        composable("create_service") {
            CreateServiceScreen(navController)
        }
        composable("edit_service/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toInt() ?: 0
            CreateServiceScreen(navController, serviceId = id)
        }
    }
}