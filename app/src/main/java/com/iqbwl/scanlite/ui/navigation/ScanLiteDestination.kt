package com.iqbwl.scanlite.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.ui.graphics.vector.ImageVector

enum class ScanLiteDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    SCANNER(
        route = "scanner",
        label = "Scan",
        icon = Icons.Rounded.QrCodeScanner
    ),
    HISTORY(
        route = "history",
        label = "Riwayat",
        icon = Icons.Rounded.History
    )
}
