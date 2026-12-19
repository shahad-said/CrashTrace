package om.edu.unizwa.aiac.crashtrace.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import om.edu.unizwa.aiac.crashtrace.data.SkidCaseEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {

    fun exportAndShareCases(context: Context, cases: List<SkidCaseEntity>) {
        if (cases.isEmpty()) return

        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val csvBuilder = StringBuilder()

        // Header with explicit units
        csvBuilder.append("CaseID,Title,Date,Condition,Friction_Coeff,Width_cm,Length_m,Speed_kmh,Latitude,Longitude\n")

        for (case in cases) {
            val dateStr = dateFormat.format(Date(case.timestamp))
            val latStr = case.latitude?.toString() ?: "N/A"
            val lonStr = case.longitude?.toString() ?: "N/A"
            val titleEscaped = "\"${case.caseTitle.replace("\"", "\"\"")}\""
            val condEscaped = "\"${case.roadCondition.replace("\"", "\"\"")}\""

            csvBuilder.append("${case.id},$titleEscaped,$dateStr,$condEscaped,${case.frictionCoeff},${case.tireWidthCm},${case.skidLengthM},${case.estimatedSpeedKmh},$latStr,$lonStr\n")
        }

        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) exportDir.mkdirs()

        val csvFile = File(exportDir, "CrashTrace_Skid_Report_${System.currentTimeMillis()}.csv")
        csvFile.writeText(csvBuilder.toString())

        val authority = "${context.packageName}.FileProvider"
        val contentUri = FileProvider.getUriForFile(context, authority, csvFile)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "CrashTrace Accident Skid Analysis Report")
            putExtra(Intent.EXTRA_TEXT, "Attached CSV report containing ${cases.size} skid mark analysis record(s).")
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share CrashTrace CSV Report"))
    }
}