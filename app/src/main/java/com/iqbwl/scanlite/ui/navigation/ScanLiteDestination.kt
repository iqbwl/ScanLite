package com.iqbwl.scanlite.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.ui.graphics.vector.ImageVector
import com.iqbwl.scanlite.R

enum class ScanLiteDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    SCANNER(
        route = "scanner",
        labelRes = R.string.tab_scanner,
        icon = Icons.Rounded.QrCodeScanner
    ),
    HISTORY(
        route = "history",
        labelRes = R.string.tab_history,
        icon = Icons.Rounded.History
    )
}
