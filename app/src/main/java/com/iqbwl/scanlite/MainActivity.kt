package com.iqbwl.scanlite

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.iqbwl.scanlite.tile.ScanLiteTileService
import com.iqbwl.scanlite.ui.navigation.ScanLiteApp
import com.iqbwl.scanlite.ui.theme.ScanLiteTheme

class MainActivity : ComponentActivity() {

    private var openScannerSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ScanLiteApplication

        setContent {
            ScanLiteTheme {
                ScanLiteApp(
                    repository = app.repository,
                    openScannerSignal = openScannerSignal
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == ScanLiteTileService.ACTION_OPEN_SCANNER) {
            openScannerSignal++
        }
    }
}
