package com.glasswidgets.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.glasswidgets.app.ui.GlassWidgetsApp
import com.glasswidgets.app.ui.theme.GlassWidgetsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GlassWidgetsTheme {
                GlassWidgetsApp()
            }
        }
    }
}
