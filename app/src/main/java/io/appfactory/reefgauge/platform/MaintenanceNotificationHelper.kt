package io.appfactory.reefgauge.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.appfactory.reefgauge.MainActivity
import io.appfactory.reefgauge.R
import io.appfactory.reefgauge.data.local.ReefGaugeDatabase
import io.appfactory.reefgauge.data.repository.AquariumRepository
import io.appfactory.reefgauge.domain.model.MaintenanceTask
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object MaintenanceNotificationHelper {
    const val CHANNEL_ID = "reefgauge_maintenance"
    const val ACTION_MARK_WC_DONE = "io.appfactory.reefgauge.ACTION_MARK_WC_DONE"
    const val ACTION_SNOOZE_1D = "io.appfactory.reefgauge.ACTION_SNOOZE_1D"
    const val ACTION_LOG_TEST = "io.appfactory.reefgauge.ACTION_LOG_TEST"
    const val ACTION_DOSING_CALC = "io.appfactory.reefgauge.ACTION_DOSING_CALC"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.notification_channel_description)
                }
            manager.createNotificationChannel(channel)
        }
    }

    fun canPostNotifications(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    fun showWaterChangeReminder(
        context: Context,
        tankName: String,
        task: MaintenanceTask,
    ): Boolean {
        ensureChannel(context)
        if (!canPostNotifications(context)) return false

        val notificationId = task.id.hashCode()
        val openIntent =
            PendingIntent.getActivity(
                context,
                notificationId,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val doneIntent = buildActionIntent(context, ACTION_MARK_WC_DONE, task.id, notificationId, 1)
        val snoozeIntent = buildActionIntent(context, ACTION_SNOOZE_1D, task.id, notificationId, 2)

        val builder =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("$tankName · ${task.title}")
                .setContentText("Scheduled aquarium maintenance is due. Mark done or snooze 1 day.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(openIntent)
                .addAction(0, "Mark Water Change Done", doneIntent)
                .addAction(0, "Snooze 1d", snoozeIntent)

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun buildActionIntent(
        context: Context,
        action: String,
        taskId: String,
        notificationId: Int,
        salt: Int,
    ): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            notificationId + salt,
            Intent(context, MaintenanceActionReceiver::class.java).apply {
                this.action = action
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra(EXTRA_NOTIFICATION_ID, notificationId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}

class MaintenanceActionReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val taskId = intent.getStringExtra(MaintenanceNotificationHelper.EXTRA_TASK_ID) ?: return
        val notificationId = intent.getIntExtra(MaintenanceNotificationHelper.EXTRA_NOTIFICATION_ID, 0)
        val action = intent.action ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = AquariumRepository(ReefGaugeDatabase.getInstance(context))
                when (action) {
                    MaintenanceNotificationHelper.ACTION_MARK_WC_DONE -> repo.markTaskDone(taskId)
                    MaintenanceNotificationHelper.ACTION_SNOOZE_1D -> repo.snoozeTask(taskId, days = 1)
                }
                if (notificationId != 0) {
                    NotificationManagerCompat.from(context).cancel(notificationId)
                }
                TankHealthWidgetUpdater.refreshAsync(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
