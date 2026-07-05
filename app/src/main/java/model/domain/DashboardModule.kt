package model.domain

import androidx.compose.ui.graphics.vector.ImageVector

data class DashboardModule(
    val title: String,
    val desc: String,
    val route: String,
    val icon: ImageVector
)