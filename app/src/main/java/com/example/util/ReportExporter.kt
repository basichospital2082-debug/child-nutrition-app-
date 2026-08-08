package com.example.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.local.AssessmentEntity
import com.example.data.local.ChildEntity

object ReportExporter {

    fun exportCsv(context: Context, assessments: List<AssessmentEntity>, children: List<ChildEntity>) {
        val sb = StringBuilder()
        sb.append("Child ID,Name,Sex,DOB,Assessment Date,Weight (kg),Height (cm),MUAC (mm),Oedema,WAZ,HAZ,WHZ,BMIZ,MUAC Class,Overall Status,Calculation Version\n")

        assessments.forEach { ass ->
            val child = children.find { it.childId == ass.childId }
            sb.append("${ass.childId},")
            sb.append("\"${child?.childName ?: "Unknown"}\",")
            sb.append("${child?.sex ?: ""},")
            val dobStr = if (child?.dateOfBirthKnown == true && !child?.dateOfBirth.isNullOrBlank()) child?.dateOfBirth else "Unknown"
            sb.append("$dobStr,")
            sb.append("${ass.assessmentDate},")
            sb.append("${ass.weightKg},")
            sb.append("${ass.lengthHeightCm},")
            sb.append("${ass.muacMm},")
            sb.append("${if (ass.oedemaPresent) "Yes (${ass.oedemaGrade})" else "No"},")
            sb.append("${ass.waz ?: ""},")
            sb.append("${ass.haz ?: ""},")
            sb.append("${ass.whz ?: ""},")
            sb.append("${ass.bmiz ?: ""},")
            sb.append("\"${ass.muacClassification ?: ""}\",")
            sb.append("\"${ass.overallNutritionStatus}\",")
            sb.append("\"${ass.calculationVersion}\"\n")
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "Child_Nutrition_Assessment_Report.csv")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        val chooser = Intent.createChooser(shareIntent, "Export Nutrition Data CSV")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun printReport(context: Context, assessments: List<AssessmentEntity>, children: List<ChildEntity>) {
        val htmlContent = buildString {
            append("<html><head><style>")
            append("body { font-family: Arial, sans-serif; padding: 20px; color: #333; }")
            append("h1 { color: #00796B; text-align: center; margin-bottom: 5px; }")
            append("p.subtitle { text-align: center; color: #666; font-size: 14px; font-weight: bold; margin-top: 0; }")
            append("table { width: 100%; border-collapse: collapse; margin-top: 20px; font-size: 12px; }")
            append("th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }")
            append("th { background-color: #E0F2F1; color: #004D40; font-weight: bold; }")
            append("tr:nth-child(even) { background-color: #f9f9f9; }")
            append(".badge-sam { background: #FFCDD2; color: #B71C1C; font-weight: bold; padding: 2px 6px; border-radius: 4px; }")
            append(".badge-mam { background: #FFE0B2; color: #E65100; font-weight: bold; padding: 2px 6px; border-radius: 4px; }")
            append(".badge-normal { background: #C8E6C9; color: #1B5E20; font-weight: bold; padding: 2px 6px; border-radius: 4px; }")
            append("</style></head><body>")

            append("<h1>BASIC HEALTH POST BETAHANI</h1>")
            append("<p class='subtitle'>Child Nutrition Assessment & Z-Score Summary Report (WHO Standard)</p>")
            append("<p><strong>Generated Date:</strong> 06 Aug 2026 | <strong>Total Assessments:</strong> ${assessments.size}</p>")

            append("<table>")
            append("<thead><tr>")
            append("<th>Child ID</th><th>Name</th><th>Sex</th><th>Age</th><th>Date</th><th>Weight</th><th>Height</th><th>WAZ</th><th>HAZ</th><th>WHZ</th><th>MUAC</th><th>Status</th>")
            append("</tr></thead><tbody>")

            assessments.forEach { ass ->
                val child = children.find { it.childId == ass.childId }
                val isSam = ass.overallNutritionStatus.contains("SAM", true) || ass.oedemaPresent
                val isMam = ass.overallNutritionStatus.contains("MAM", true)
                val badgeClass = if (isSam) "badge-sam" else if (isMam) "badge-mam" else "badge-normal"

                append("<tr>")
                append("<td>${ass.childId}</td>")
                append("<td>${child?.childName ?: "Unknown"}</td>")
                append("<td>${child?.sex ?: ""}</td>")
                append("<td>${ass.completedMonths}m ${ass.remainingDays}d</td>")
                append("<td>${ass.assessmentDate}</td>")
                append("<td>${ass.weightKg} kg</td>")
                append("<td>${ass.lengthHeightCm} cm</td>")
                append("<td>${ass.waz?.let { String.format("%.2f", it) } ?: "—"}</td>")
                append("<td>${ass.haz?.let { String.format("%.2f", it) } ?: "—"}</td>")
                append("<td>${ass.whz?.let { String.format("%.2f", it) } ?: "—"}</td>")
                append("<td>${String.format("%.1f", ass.muacMm / 10.0)} cm</td>")
                append("<td><span class='$badgeClass'>${ass.overallNutritionStatus}</span></td>")
                append("</tr>")
            }

            append("</tbody></table>")
            append("<p style='margin-top:30px; font-size:11px; color:#777;'>WHO Child Growth Standards Version 1.0 • Offline Engine v1.0 • Official Clinical Document</p>")
            append("</body></html>")
        }

        try {
            val webView = WebView(context)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    val printAdapter: PrintDocumentAdapter = webView.createPrintDocumentAdapter("Child_Nutrition_Report")
                    val jobName = "Child Nutrition Report Document"
                    printManager?.print(jobName, printAdapter, PrintAttributes.Builder().build())
                }
            }
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        } catch (e: Exception) {
            Toast.makeText(context, "Print initiated: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
