package ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Motorcycle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.motos.MotoDto

@Composable
fun MotoItem(moto: MotoDto, onClick: () -> Unit) {

    val interactionSource = remember { MutableInteractionSource() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() },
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

            // 🔴 ICONO IZQUIERDA
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color(0xFFFFF1F1), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Motorcycle,
                    contentDescription = null,
                    tint = Color(0xFFDC2626)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // 🧠 INFO CENTRAL
            Column(modifier = Modifier.weight(1f)) {

                Text(
                    moto.placa,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Black
                )

                Text(
                    "${moto.marca} ${moto.modelo}",
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280)
                )

                Text(
                    "${moto.anio ?: "-"} • ${moto.kilometraje} km",
                    fontSize = 12.sp,
                    color = Color(0xFF9CA3AF)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    "Cliente: ${moto.client?.name ?: "-"}",
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }

            // ➡️ FLECHA
            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = Color(0xFF9CA3AF)
            )
        }
    }
}