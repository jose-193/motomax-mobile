package ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Motorcycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.parcial_sebastiangranoblesardila.network.RetrofitInstance
import model.motos.MotoDto
import repository.MotoRepository
import viewmodel.MotoViewModel
import viewmodel.MotoViewModelFactory

import androidx.navigation.NavController
import ui.components.MotoItem

@Composable
fun MotosScreen(
    navController: NavController,
    viewModel: MotoViewModel = viewModel(
        factory = MotoViewModelFactory(
            MotoRepository(
                RetrofitInstance.getApiService(LocalContext.current)
            )
        )
    )
) {
    val motos by viewModel.motos.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val error by viewModel.error.observeAsState(null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F7))
            .padding(16.dp)
    ) {
        Text(
            "Motos",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            "Vehículos registrados en el sistema",
            fontSize = 13.sp,
            color = Color(0xFF6B7280)
        )
        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            error != null -> Text(error ?: "", color = Color.Red, modifier = Modifier.align(Alignment.CenterHorizontally))
            motos.isEmpty() -> Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Motorcycle,
                    contentDescription = null,
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "No hay motos registradas",
                    color = Color(0xFF6B7280)
                )
            }
            else -> LazyColumn (
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ){
                items(motos) { moto ->
                    MotoItem(moto) {
                        navController.navigate("moto_detail/${moto.id}")
                    }
                }
            }
        }
    }
}

