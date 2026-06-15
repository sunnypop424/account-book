package com.jinsun.kakeibo.report

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/** 텍스트/이미지 리포트를 시스템 공유 시트(카카오톡 등)로 보낸다. */
object ReportShare {

    fun shareText(context: Context, report: MonthlyReport) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, ReportFormatter.toText(report))
        }
        context.startActivity(Intent.createChooser(intent, "월간 리포트 공유"))
    }

    fun shareImage(context: Context, report: MonthlyReport) {
        val bitmap = ReportImageRenderer.render(context, report)
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "kakeibo-${report.month.year}-${report.month.monthValue}.png")
        file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "com.jinsun.kakeibo.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "월간 리포트 공유"))
    }
}
