package com.jinsun.kakeibo.worker

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.jinsun.kakeibo.Graph
import java.io.File
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * 자동 백업 — 매주 한 번 내역·규칙을 JSON으로 Downloads 폴더에 저장한다.
 * 폰 분실·고장 시 최근 1주 이내 데이터까지는 복원할 수 있다.
 */
class AutoBackupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Graph.init(applicationContext)
        return runCatching {
            val json = Graph.repository.exportJson()
            writeToDownloads(json)
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }

    private fun writeToDownloads(json: String) {
        val fileName = "kakeibo-backup-${LocalDate.now()}.json"
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/json")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = applicationContext.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("downloads insert failed")
            resolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                ?: error("stream open failed")
        } else {
            // API 26~28: 앱 외부 저장 영역 (파일 관리자에서 Android/data/.../files 로 접근 가능)
            val dir = applicationContext.getExternalFilesDir(null) ?: applicationContext.filesDir
            File(dir, fileName).writeText(json, Charsets.UTF_8)
        }
    }

    companion object {
        private const val WORK_NAME = "auto-backup"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(1, TimeUnit.DAYS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request
            )
        }

        /** 설정 화면의 "지금 백업" — 같은 로직을 일회성으로 실행 */
        fun runNow(context: Context) {
            WorkManager.getInstance(context).enqueue(
                androidx.work.OneTimeWorkRequestBuilder<AutoBackupWorker>().build()
            )
        }
    }
}
