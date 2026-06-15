package com.jinsun.kakeibo.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.jinsun.kakeibo.Graph
import com.jinsun.kakeibo.parser.PaymentParser
import com.jinsun.kakeibo.worker.BudgetAlert
import kotlinx.coroutines.launch

/** 카드사 결제 문자를 수신해 파싱·저장한다. */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        Graph.init(context)

        // 멀티파트 문자는 조각으로 나뉘어 오므로 합쳐서 처리
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val fullBody = messages.joinToString("") { it.messageBody ?: "" }
        val timestamp = messages.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()

        val parsed = PaymentParser.parse(fullBody, timestamp) ?: return

        val pending = goAsync()
        val appContext = context.applicationContext
        Graph.appScope.launch {
            try {
                if (Graph.repository.ingest(parsed, fullBody, source = "SMS")) {
                    BudgetAlert.check(appContext)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
