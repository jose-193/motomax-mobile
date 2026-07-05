package ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import ui.theme.TextMain

@Composable
fun ScreenHeader(title: String) {
    Text(
        text = title,
        color = TextMain,
        fontWeight = FontWeight.Bold,
        fontSize = MaterialTheme.typography.headlineMedium.fontSize
    )
}