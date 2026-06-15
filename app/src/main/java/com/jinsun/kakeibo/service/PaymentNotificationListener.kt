package com.jinsun.kakeibo.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.jinsun.kakeibo.Graph
import com.jinsun.kakeibo.parser.PaymentParser
import com.jinsun.kakeibo.worker.BudgetAlert
import kotlinx.coroutines.launch

/**
 * 카카오톡(알림톡)·페이/은행 앱 푸시에서 결제 알림을 가로채 저장한다.
 * 문자(SMS)는 SmsReceiver가 처리하지만, MMS/RCS는 SMS_RECEIVED 브로드캐스트로
 * 오지 않아 리시버가 놓친다(예: 삼성카드 "[Web발신]" 승인 MMS). 그래서 기본
 * 메시지 앱 알림도 함께 감시해 MMS 결제까지 잡는다. SMS가 양쪽(리시버+알림)으로
 * 이중 수집될 수 있으나 최종 중복 제거는 Repository가 보장한다.
 */
class PaymentNotificationListener : NotificationListenerService() {

    private val watchedPackages = setOf(
        "com.kakao.talk",                  // 카카오톡 (카드사 알림톡)
        "com.kakaopay.app",                // 카카오페이
        "viva.republica.toss",             // 토스
        "com.nhnent.payapp",               // 페이코
        "com.shinhancard.smartshinhan",    // 신한카드
        "com.kbcard.cxh.appcard",          // KB Pay
        "com.hanaskcard.paycla",           // 하나카드
        "kr.co.samsungcard.mpocket",       // 삼성카드
        "com.lcacApp",                     // 롯데카드
        "com.hyundaicard.appcard",         // 현대카드
        "nh.smart.card",                   // NH카드
        "com.wooricard.smartapp"           // 우리카드
    )

    // 기본 메시지 앱 — MMS/RCS 결제 알림은 SmsReceiver가 못 받으므로 여기서 보강
    private val messagingPackages = setOf(
        "com.samsung.android.messaging",   // 삼성 메시지
        "com.google.android.apps.messaging" // Google 메시지
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in watchedPackages && sbn.packageName !in messagingPackages) return
        // 알림 요약(그룹 서머리)은 개별 알림과 중복되므로 건너뜀
        if (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        Graph.init(applicationContext)

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val text = bigText ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val fullText = listOf(title, text).filter { it.isNotBlank() }.joinToString("\n")
        if (fullText.isBlank()) return

        val parsed = PaymentParser.parse(fullText, sbn.postTime) ?: return

        val source = when {
            sbn.packageName == "com.kakao.talk" -> "KAKAO"
            sbn.packageName in messagingPackages -> "SMS" // 문자(SMS/MMS) — SmsReceiver와 동일 출처로 취급
            else -> "PUSH"
        }
        val appContext = applicationContext
        Graph.appScope.launch {
            if (Graph.repository.ingest(parsed, fullText, source = source)) {
                BudgetAlert.check(appContext)
            }
        }
    }
}
