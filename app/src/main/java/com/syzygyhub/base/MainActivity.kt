package com.syzygyhub.base

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.syzygyhub.base.navigation.AppNavigation
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appModule = (application as SyzygyBaseApplication).appModule

        setContent {
            // No theme argument: light or dark follows the system.
            SyzygyThemeProvider {
                AppNavigation(appModule)
            }
        }
    }
}
