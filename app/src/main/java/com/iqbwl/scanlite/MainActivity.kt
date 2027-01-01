package com.iqbwl.scanlite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.iqbwl.scanlite.ui.navigation.ScanLiteApp
import com.iqbwl.scanlite.ui.theme.ScanLiteTheme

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
