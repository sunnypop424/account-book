package com.jinsun.kakeibo.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.jinsun.kakeibo.mms.MmsReader
import java.util.concurrent.TimeUnit

/**
 * content://mms를 스캔해 새 MMS 결제 메시지를 수집한다.
 * WAP push 수신 직후엔 본문이 아직 다운로드 중일 수 있어 약간의 지연 후 실행한다.
 * 수집은 중복 제거가 보장되므로 여러 번 실행돼도 안전하다.
 */
class MmsScanWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        MmsReader.scan(applicationContext)
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "mms-scan"

        /** WAP push 수신 시: 자동 다운로드 여유를 두고 한 번 스캔. 연속 push는 합쳐진다. */
        fun schedule(context: Context) {
            val request = OneTimeWorkRequestBuilder<MmsScanWorker>()
                .setInitialDelay(12, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
        }

        /** 앱 진입 등 즉시 따라잡기 스캔(놓친 MMS 보강). */
        fun runNow(context: Context) {
            WorkManager.getInstance(context).enqueue(
                OneTimeWorkRequestBuilder<MmsScanWorker>().build()
            )
        }
    }
}
