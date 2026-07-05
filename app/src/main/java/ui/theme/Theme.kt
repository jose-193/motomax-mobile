package ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.parcial_sebastiangranoblesardila.ui.theme.Typography
import ui.theme.Typography

private val MotomaxColorScheme = lightColorScheme(

    primary = RedMain,
    onPrimary = BgCard,

    background = BgMain,
    surface = BgCard,
    surfaceVariant = Color.White,        // ← esto es lo que colorea los items del drawer
    onSurfaceVariant = Color(0xFF111118),

    onBackground = TextMain,
    onSurface = TextMain,

    outline = Border
)

@Composable
fun MotomaxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MotomaxColorScheme,
        typography = Typography(),
        shapes = Shapes(),
        content = content
    )
}