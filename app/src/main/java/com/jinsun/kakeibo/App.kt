package com.jinsun.kakeibo

import android.app.Application
import android.content.Context
import com.jinsun.kakeibo.data.SettingsStore
import com.jinsun.kakeibo.data.TransactionRepository
import com.jinsun.kakeibo.data.db.AppDatabase
import com.jinsun.kakeibo.worker.AutoBackupWorker
import com.jinsun.kakeibo.worker.MmsScanWorker
import com.jinsun.kakeibo.worker.MonthlyReportWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** 간단한 수동 DI. 개인용 앱이라 Hilt 없이 싱글톤으로 충분. */
object Graph {
    lateinit var repository: TransactionRepository
        private set
    lateinit var settings: SettingsStore
        private set
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun init(context: Context) {
        if (::repository.isInitialized) return
        val db = AppDatabase.get(context)
        repository = TransactionRepository(db.transactionDao(), db.ruleDao(), db.recurringDao())
        settings = SettingsStore(context.applicationContext)
        appScope.launch {
            repository.seedDefaultRulesIfEmpty()
            repository.recordDueRecurring()
        }
    }
}

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
        MonthlyReportWorker.schedule(this)
        AutoBackupWorker.schedule(this)
        // 앱 실행 중 못 받았거나 알림 가림으로 놓친 MMS 결제 메시지 따라잡기
        MmsScanWorker.runNow(this)
    }
}
