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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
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
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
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
            val view = LocalView.current
            if (!view.isInEditMode) {
                DisposableEffect(view, darkTheme) {
                    val barStyle =
                        SystemBarStyle.auto(
                            lightScrim = Color.TRANSPARENT,
                            darkScrim = Color.TRANSPARENT,
                        ) { darkTheme }
                    enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                    onDispose {}
                }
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

    override fun onResume() {
        super.onResume()
        viewModel.refreshEntitlements()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        shortcutActionState.value = intent.action
    }
}
