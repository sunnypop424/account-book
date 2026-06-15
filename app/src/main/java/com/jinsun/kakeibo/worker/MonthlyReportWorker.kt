package com.jinsun.kakeibo.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.jinsun.kakeibo.ui.MainActivity
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.util.concurrent.TimeUnit

/**
 * 매일 오전에 한 번 실행되어, 오늘이 1일이면
 * "지난달 리포트가 준비됐어요" 알림을 띄운다.
 * 알림을 탭하면 앱이 지난달 공유 미리보기를 연다.
 */
class MonthlyReportWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now()
        // 고정지출 기록은 매일 확인 (멱등 — 이미 기록된 달은 건너뜀)
        com.jinsun.kakeibo.Graph.init(applicationContext)
        com.jinsun.kakeibo.Graph.repository.recordDueRecurring(today)
        if (today.dayOfMonth != 1) return Result.success()
        if (ContextCompat.checkSelfPermission(
                applicationContext, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        val lastMonth = YearMonth.from(today).minusMonths(1)
        notify(lastMonth)
        return Result.success()
    }

    private fun notify(month: YearMonth) {
        val nm = applicationContext.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "월간 리포트", NotificationManager.IMPORTANCE_DEFAULT)
        )

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_REPORT_MONTH, "${month.year}-${month.monthValue}")
        }
        val pending = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_share)
            .setContentTitle("${month.monthValue}월 리포트가 준비됐어요")
            .setContentText("식비·생활비 내역을 확인하고 공유해 보세요")
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        nm.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val CHANNEL_ID = "monthly_report"
        private const val NOTIFICATION_ID = 1001
        private const val WORK_NAME = "monthly-report-check"

        /** 매일 오전 9시경 1회 검사하도록 등록 (1일이 아니면 곧바로 종료). */
        fun schedule(context: Context) {
            val now = LocalDateTime.now()
            var next = now.toLocalDate().atTime(9, 0)
            if (!next.isAfter(now)) next = next.plusDays(1)
            val initialDelay = Duration.between(now, next)

            val request = PeriodicWorkRequestBuilder<MonthlyReportWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(initialDelay.toMinutes(), TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request
            )
        }
    }
}
