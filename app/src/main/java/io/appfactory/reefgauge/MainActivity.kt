package io.appfactory.reefgauge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.appfactory.reefgauge.ui.AppRoot
import io.appfactory.reefgauge.ui.theme.AppFactoryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppFactoryTheme {
                AppRoot()
            }
        }
    }
}
