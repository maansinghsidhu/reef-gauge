package io.appfactory.reefgauge

import android.app.Application

class ReefGaugeApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
