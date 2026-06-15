package com.jinsun.kakeibo.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.jinsun.kakeibo.worker.MmsScanWorker

/**
 * MMS 도착(WAP push)을 받아 수집 스캔을 예약한다.
 * WAP push 자체엔 본문이 없고 시스템이 비동기로 다운로드하므로,
 * 여기서는 트리거만 하고 실제 읽기는 [MmsScanWorker]가 약간의 지연 후 수행한다.
 */
class MmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.WAP_PUSH_RECEIVED_ACTION) return
        MmsScanWorker.schedule(context.applicationContext)
    }
}
