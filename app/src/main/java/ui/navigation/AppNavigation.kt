package com.example.parcial_sebastiangranoblesardila.presentation

import MainScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import com.example.parcial_sebastiangranoblesardila.viewmodel.ServiceViewModel
import com.example.parcial_sebastiangranoblesardila.viewmodel.UserViewModel
import com.example.parcial_sebastiangranoblesardila.viewmodel.UserViewModelFactory
import ui.screens.ClientDetailScreen
import ui.screens.ClientScreen
import ui.screens.CreateMotoScreen
import ui.screens.InventoryDetailScreen
import ui.screens.InventoryEditScreen
import ui.screens.InventoryScreen
import ui.screens.MotoDetailScreen
import repository.InventoryRepository
import viewmodel.InventoryViewModel
import viewmodel.InventoryViewModelFactory
import ui.screens.MotosScreen
import ui.screens.ServiceDetailScreen
import ui.screens.ServiceOrderScreen
import ui.screens.ServicesScreen
import ui.clients.ClientCreateScreen
import repository.ClientRepository
import repository.MotoRepository
import repository.ServiceOrderRepository
import repository.ServiceRepository
import ui.layout.AppScaffold
import viewmodel.ClientCreateViewModel
import viewmodel.ClientCreateViewModelFactory
import viewmodel.ClientDetailViewModel
import viewmodel.ClientDetailViewModelFactory
import viewmodel.ClientViewModel
import viewmodel.ClientViewModelFactory
import viewmodel.CreateMotoViewModel
import viewmodel.CreateMotoViewModelFactory
import viewmodel.MotoViewModel
import viewmodel.MotoViewModelFactory
import viewmodel.ServiceDetailViewModel
import viewmodel.ServiceDetailViewModelFactory
import viewmodel.ServiceOrderViewModel
import viewmodel.ServiceOrderViewModelFactory

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val userViewModel: UserViewModel =
        viewModel(factory = UserViewModelFactory(LocalContext.current))

    AppScaffold(
        navController = navController,
        userViewModel = userViewModel
    )
}