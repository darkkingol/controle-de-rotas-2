package com.controlederotas2.app.ui.shell

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppSection(val label: String, val icon: ImageVector) {
    INICIO("Início", Icons.Rounded.Home),
    VIAGENS("Viagens", Icons.Rounded.Route),
    RECIBOS("Recibos", Icons.Rounded.ReceiptLong),
    HISTORICO("Histórico", Icons.Rounded.History),
    COMPARAR("Comparar", Icons.Rounded.CompareArrows),
    AJUSTES("Ajustes", Icons.Rounded.Settings)
}

val bottomBarSections = listOf(
    AppSection.INICIO,
    AppSection.VIAGENS,
    AppSection.HISTORICO,
    AppSection.COMPARAR
)
