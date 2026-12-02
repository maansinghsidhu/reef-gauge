package io.appfactory.reefgauge.platform

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import io.appfactory.reefgauge.domain.engine.AquariumChemistryEngine
import io.appfactory.reefgauge.domain.engine.BackupAndReportEngine
import io.appfactory.reefgauge.domain.engine.NitrogenCycleEngine
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.WaterTestLog
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class ReportExportManager(private val context: Context) {
    private fun exportDir(): File = File(context.cacheDir, "exports").apply { mkdirs() }

    fun clearExportCache(): Int {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) return 0
        var removed = 0
        dir.listFiles()?.forEach { file ->
            if (file.delete()) {
                removed++
            }
        }
        return removed
    }

    fun writeBackupJsonFile(rawJson: String): File {
        val file = File(exportDir(), "reefgauge-backup.json")
        file.writeText(rawJson)
        return file
    }

    fun writeWaterHistoryCsv(tank: TankProfile, logs: List<WaterTestLog>): File {
        val safeSlug =
            tank.name
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
                .ifBlank { "tank" }
        val file = File(exportDir(), "reefgauge-$safeSlug-history.csv")
        file.writeText(BackupAndReportEngine.exportWaterHistoryCsv(tank, logs))
        return file
    }

    fun writeTankCarePdf(tank: TankProfile, logs: List<WaterTestLog>): File {
        val safeSlug =
            tank.name
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
                .ifBlank { "tank" }
        val file = File(exportDir(), "reefgauge-$safeSlug-report.pdf")
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint =
            Paint().apply {
                color = Color.rgb(8, 145, 178)
                textSize = 20f
                isFakeBoldText = true
            }
        val headingPaint =
            Paint().apply {
                color = Color.rgb(12, 32, 46)
                textSize = 13f
                isFakeBoldText = true
            }
        val bodyPaint =
            Paint().apply {
                color = Color.rgb(40, 58, 72)
                textSize = 10.5f
            }

        var y = 48f
        canvas.drawText("ReefGauge — Tank Care & Water History Report", 36f, y, titlePaint)
        y += 26f
        canvas.drawText(
            "Tank: ${tank.name} (${tank.tankType.displayName}) · ${tank.volumeLiters} L",
            36f,
            y,
            headingPaint,
        )
        y += 18f
        canvas.drawText(
            "Targets: pH ${tank.targetPhMin}-${tank.targetPhMax} | " +
                "Temp ${tank.targetTempMinC}-${tank.targetTempMaxC}°C | " +
                "WC ${tank.waterChangePercent}% every ${tank.waterChangeIntervalDays}d",
            36f,
            y,
            bodyPaint,
        )
        y += 24f

        val health = AquariumChemistryEngine.evaluateTankHealth(tank, logs.maxByOrNull { it.timestampEpochMs })
        val cycle = NitrogenCycleEngine.assessCycle(logs)
        canvas.drawText("Health Score: ${health.score}/100 · Cycle: ${cycle.stage.displayName}", 36f, y, headingPaint)
        y += 18f
        canvas.drawText(cycle.guidance.take(92), 36f, y, bodyPaint)
        y += 28f

        canvas.drawText("Recent Water Chemistry Logs", 36f, y, headingPaint)
        y += 18f
        val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC)
        logs.sortedByDescending { it.timestampEpochMs }.take(20).forEach { log ->
            if (y < 790f) {
                val date = fmt.format(Instant.ofEpochMilli(log.timestampEpochMs))
                val line =
                    "$date | NH3:${log.ammoniaPpm} NO2:${log.nitritePpm} NO3:${log.nitratePpm} " +
                        "pH:${log.ph} KH:${log.khDkh} Temp:${log.tempC}°C"
                canvas.drawText(line, 36f, y, bodyPaint)
                y += 16f
            }
        }

        document.finishPage(page)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()
        return file
    }

    fun shareFile(file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        val chooser =
            Intent.createChooser(intent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        runCatching { context.startActivity(chooser) }
    }
}
