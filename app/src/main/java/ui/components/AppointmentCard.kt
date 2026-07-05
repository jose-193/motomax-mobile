package com.example.parcial_sebastiangranoblesardila.presentation

import android.icu.text.NumberFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parcial_sebastiangranoblesardila.viewmodel.UserViewModel
import model.ui.AppointmentUi

@Composable
fun AppointmentCard(
    cita: AppointmentUi,
    userViewModel: UserViewModel,
    currencyFormat: NumberFormat,
    myRed: Color,
    plateYellow: Color,
    myGrey: Color,
    myBlue: Color,
    isHistory: Boolean,
    userRole: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(6.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isHistory) Color.LightGray else myRed.copy(alpha = 0.3f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // 🔹 Cliente
            Text(
                text = cita.cliente,
                fontSize = 18.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 🔹 Placa
            Text(
                text = "Placa: ${cita.placa}",
                fontSize = 14.sp,
                color = plateYellow
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 🔹 Estado
            Text(
                text = "Estado: ${cita.status}",
                fontSize = 14.sp,
                color = if (cita.status == "TERMINADA") myGrey else myRed
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 🔹 Mano de obra
            Text(
                text = "Mano de obra: ${currencyFormat.format(cita.manoObra)}",
                fontSize = 14.sp,
                color = myBlue
            )
        }
    }
}
