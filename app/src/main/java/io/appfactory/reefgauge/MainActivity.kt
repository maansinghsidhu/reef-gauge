package io.appfactory.reefgauge

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.appfactory.reefgauge.domain.model.ThemeMode
import io.appfactory.reefgauge.platform.AppLocaleManager
import io.appfactory.reefgauge.ui.AppRoot
import io.appfactory.reefgauge.ui.state.ReefGaugeViewModel
import io.appfactory.reefgauge.ui.theme.AppFactoryTheme

class MainActivity : ComponentActivity() {
    private val shortcutActionState = mutableStateOf<String?>(null)

    private val viewModel: ReefGaugeViewModel by viewModels {
        val app = application as ReefGaugeApplication
        ReefGaugeViewModel.Factory(applicationContext, app.container)
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            shortcutActionState.value = intent?.action
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme =
                when (state.preferences.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
            LaunchedEffect(darkTheme) {
                val barStyle =
                    if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }
            AppFactoryTheme(
                darkTheme = darkTheme,
                dynamicColor = state.preferences.dynamicColor,
            ) {
                AppRoot(
                    viewModel = viewModel,
                    initialShortcutAction = shortcutActionState.value,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        shortcutActionState.value = intent.action
    }
}
