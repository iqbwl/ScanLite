package com.scanlite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.scanlite.app.ui.navigation.ScanLiteApp
import com.scanlite.app.ui.theme.ScanLiteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ScanLiteApplication

        setContent {
            ScanLiteTheme {
                ScanLiteApp(repository = app.repository)
            }
        }
    }
}
