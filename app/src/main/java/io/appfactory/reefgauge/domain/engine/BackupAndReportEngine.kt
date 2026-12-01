package io.appfactory.reefgauge.domain.engine

import io.appfactory.reefgauge.domain.model.ReefGaugeBackupPayload
import io.appfactory.reefgauge.domain.model.TankProfile
import io.appfactory.reefgauge.domain.model.WaterTestLog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

object BackupAndReportEngine {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun encodeBackup(payload: ReefGaugeBackupPayload): String = json.encodeToString(payload)

    fun decodeBackup(rawJson: String): Result<ReefGaugeBackupPayload> =
        runCatching {
            val decoded = json.decodeFromString<ReefGaugeBackupPayload>(rawJson)
            require(decoded.schemaVersion >= 1) { "Unsupported backup schema version." }
            decoded
        }

    fun exportWaterHistoryCsv(
        tank: TankProfile,
        logs: List<WaterTestLog>,
    ): String {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME.withZone(ZoneOffset.UTC)
        val header =
            "timestamp_utc,tank_name,nh3_ppm,no2_ppm,no3_ppm,ph,kh_dkh,gh_dgh," +
                "temp_c,sg,ca_ppm,alk_dkh,mg_ppm,notes"
        val rows =
            logs.sortedByDescending { it.timestampEpochMs }.map { log ->
                val ts = formatter.format(Instant.ofEpochMilli(log.timestampEpochMs))
                val safeName = escapeCsv(tank.name)
                val safeNotes = escapeCsv(log.notes)
                listOf(
                    ts,
                    safeName,
                    log.ammoniaPpm.toString(),
                    log.nitritePpm.toString(),
                    log.nitratePpm.toString(),
                    log.ph.toString(),
                    log.khDkh.toString(),
                    log.ghDgh.toString(),
                    log.tempC.toString(),
                    log.salinitySg?.toString() ?: "",
                    log.calciumPpm?.toString() ?: "",
                    log.alkalinityDkh?.toString() ?: "",
                    log.magnesiumPpm?.toString() ?: "",
                    safeNotes,
                ).joinToString(",")
            }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun escapeCsv(value: String): String {
        val sanitized = value.replace("\"", "\"\"")
        return if (sanitized.contains(',') || sanitized.contains('\n') || sanitized.contains('"')) {
            "\"$sanitized\""
        } else {
            sanitized
        }
    }
}
