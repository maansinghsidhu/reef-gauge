package io.appfactory.reefgauge.platform

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.appfactory.reefgauge.MainActivity
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.data.local.ReefGaugeDatabase
import io.appfactory.reefgauge.data.local.toDomain
import io.appfactory.reefgauge.data.prefs.UserPreferencesRepository
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.model.ParameterStatus
import io.appfactory.reefgauge.domain.model.TankHealthSummary
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.WaterTestLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.max

class TankHealthWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = ReefGaugeDatabase.getInstance(context)
        val prefs = UserPreferencesRepository(context).current()
        val tanks = db.tankDao().getAll().map { it.toDomain() }
        val activeTank = tanks.firstOrNull { it.id == prefs.activeTankId } ?: tanks.firstOrNull()
        val latestLog = activeTank?.let { db.waterTestDao().getLatestForTank(it.id)?.toDomain() }
        val health = activeTank?.let { AquariumChemistryEngine.evaluateTankHealth(it, latestLog) }

        provideContent {
            GlanceTheme {
                TankHealthWidgetContent(
                    context = context,
                    tank = activeTank,
                    latestLog = latestLog,
                    health = health,
                )
            }
        }
    }
}

@Composable
private fun TankHealthWidgetContent(
    context: Context,
    tank: TankProfile?,
    latestLog: WaterTestLog?,
    health: TankHealthSummary?,
) {
    val openIntent = Intent(context, MainActivity::class.java)
    Column(
        modifier =
        GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.widgetBackground)
            .clickable(actionStartActivity(openIntent))
            .padding(14.dp),
    ) {
        Text(
            text = context.getString(R.string.widget_header),
            style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        if (tank == null) {
            Text(
                text = context.getString(R.string.widget_empty_tank),
                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 14.sp),
            )
            return@Column
        }
        WidgetTankHeaderRow(context = context, tank = tank, health = health)
        Spacer(modifier = GlanceModifier.height(6.dp))
        WidgetReadoutAndNextWc(context = context, tank = tank, latestLog = latestLog)
    }
}

@Composable
private fun WidgetTankHeaderRow(context: Context, tank: TankProfile, health: TankHealthSummary?) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = tank.name,
            modifier = GlanceModifier.defaultWeight(),
            style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
        val scoreColor =
            when (health?.status) {
                ParameterStatus.DANGER -> GlanceTheme.colors.error
                ParameterStatus.CAUTION -> GlanceTheme.colors.tertiary
                else -> GlanceTheme.colors.primary
            }
        Text(
            text = context.getString(R.string.widget_score_format, health?.score ?: 0),
            style = TextStyle(color = scoreColor, fontSize = 15.sp, fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun WidgetReadoutAndNextWc(context: Context, tank: TankProfile, latestLog: WaterTestLog?) {
    val readout =
        if (latestLog != null) {
            context.getString(
                R.string.widget_readout_format,
                latestLog.ammoniaPpm.toString(),
                latestLog.nitritePpm.toString(),
                latestLog.nitratePpm.toString(),
                latestLog.ph.toString(),
            )
        } else {
            context.getString(R.string.widget_no_logs)
        }
    Text(
        text = readout,
        style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp),
        maxLines = 1,
    )
    Spacer(modifier = GlanceModifier.height(6.dp))
    val daysSinceWc =
        if (tank.lastWaterChangeEpochMs > 0L) {
            ((System.currentTimeMillis() - tank.lastWaterChangeEpochMs) / 86_400_000L).toInt()
        } else {
            0
        }
    val daysUntilWc = max(0, tank.waterChangeIntervalDays - daysSinceWc)
    val wcText =
        if (daysUntilWc == 0) {
            context.getString(R.string.widget_wc_today_format, tank.waterChangePercent)
        } else {
            context.getString(R.string.widget_wc_days_format, daysUntilWc, tank.waterChangePercent)
        }
    Text(
        text = wcText,
        style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium),
        maxLines = 1,
    )
}

class TankHealthWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TankHealthWidget()
}

object TankHealthWidgetUpdater {
    fun refreshAsync(context: Context) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { TankHealthWidget().updateAll(appContext) }
        }
    }
}
