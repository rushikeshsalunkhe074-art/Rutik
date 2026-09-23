package com.example.service

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.AccessLog
import com.example.data.model.Employee
import com.example.data.model.IntruderAlert
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExportHelper {

    fun exportEmployeesToCsv(context: Context, employees: List<Employee>): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(reportsDir, "SentinelAI_Employees_$timeStamp.csv")

        FileWriter(file).use { writer ->
            writer.append("ID,BadgeNumber,FullName,Department,Role,ClearanceLevel,EnrolledAngles,CreatedAt\n")
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            for (emp in employees) {
                writer.append("\"${emp.id}\",")
                writer.append("\"${emp.badgeNumber}\",")
                writer.append("\"${emp.fullName.replace("\"", "\"\"")}\",")
                writer.append("\"${emp.department}\",")
                writer.append("\"${emp.role}\",")
                writer.append("\"Level ${emp.clearanceLevel}\",")
                writer.append("${emp.enrolledAnglesCount},")
                writer.append("\"${dateFormat.format(Date(emp.createdAt))}\"\n")
            }
        }
        return file
    }

    fun exportIncidentLogsToCsv(
        context: Context,
        alerts: List<IntruderAlert>,
        logs: List<AccessLog>
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(reportsDir, "SentinelAI_SecurityLogs_$timeStamp.csv")

        FileWriter(file).use { writer ->
            writer.append("LogType,Timestamp,SubjectName,BadgeOrId,CameraZone,ThreatLevel,Status,Confidence,EuclideanDistance,Notes\n")
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

            // Intruder alerts
            for (alert in alerts) {
                writer.append("INTRUDER_ALERT,")
                writer.append("\"${dateFormat.format(Date(alert.timestamp))}\",")
                writer.append("\"UNKNOWN INTRUDER\",")
                writer.append("\"${alert.id.take(8)}\",")
                writer.append("\"${alert.cameraName}\",")
                writer.append("\"${alert.threatLevel.label}\",")
                writer.append("\"${alert.status.label}\",")
                writer.append("${"%.2f".format(alert.confidence)},")
                writer.append("${"%.3f".format(alert.distance)},")
                writer.append("\"${(alert.geminiDescription ?: alert.guardNotes).replace("\"", "\"\"")}\"\n")
            }

            // Access logs
            for (log in logs) {
                writer.append(if (log.isKnown) "EMPLOYEE_VERIFIED," else "UNAUTHORIZED_ENTRY,")
                writer.append("\"${dateFormat.format(Date(log.timestamp))}\",")
                writer.append("\"${log.personName.replace("\"", "\"\"")}\",")
                writer.append("\"${log.badgeNumber}\",")
                writer.append("\"${log.cameraName}\",")
                writer.append(if (log.isAfterHours) "\"AFTER_HOURS_FLAG\"" else "\"NORMAL\"", ",")
                writer.append(if (log.isKnown) "\"GRANTED\"" else "\"DENIED\"", ",")
                writer.append("${"%.2f".format(log.confidence)},")
                writer.append("${"%.3f".format(log.distance)},")
                writer.append("\"${log.notes.replace("\"", "\"\"")}\"\n")
            }
        }
        return file
    }

    fun shareCsvFile(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Export SentinelAI Security Report"))
    }
}
