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
import com.jinsun.kakeibo.Graph
import com.jinsun.kakeibo.ui.MainActivity
import java.time.YearMonth
import java.time.ZoneId

/**
 * 식비 예산 알림 — 결제가 수집될 때마다 이번 달 식비 합계를 확인해
 * 예산의 80%, 100%를 처음 넘는 순간 한 번씩만 알린다.
 */
object BudgetAlert {

    private const val CHANNEL_ID = "budget"
    private const val NOTIFICATION_ID = 1002

    suspend fun check(context: Context) {
        val budget = Graph.settings.foodBudget
        if (budget <= 0) return
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val month = YearMonth.now()
        val monthKey = "${month.year}-${month.monthValue}"
        val zone = ZoneId.systemDefault()
        val from = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val until = month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val spent = Graph.repository.sumFood(from, until)

        val level = when {
            spent >= budget -> 100
            spent * 100 >= budget * 80 -> 80
            else -> 0
        }
        if (level == 0 || Graph.settings.notifiedLevel(monthKey) >= level) return
        Graph.settings.setNotifiedLevel(monthKey, level)

        val title = if (level >= 100) "식비 예산을 넘었어요" else "식비 예산의 80%를 썼어요"
        val text = "이번 달 식비 %,d원 / 예산 %,d원".format(spent, budget)
        notify(context, title, text)
    }

    private fun notify(context: Context, title: String, text: String) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "식비 예산", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        nm.notify(
            NOTIFICATION_ID,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build()
        )
    }
}
