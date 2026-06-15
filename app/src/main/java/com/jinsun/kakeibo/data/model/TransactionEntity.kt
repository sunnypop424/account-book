package com.jinsun.kakeibo.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 결제 내역 한 건.
 *
 * [dedupKey]는 (금액 + 정규화된 가맹점명 + 5분 시간 버킷)으로 만들어지며,
 * 같은 결제가 문자/카카오톡/앱 푸시로 동시에 들어와도 한 건만 저장되도록 한다.
 */
@Entity(
    tableName = "transactions",
    indices = [Index(value = ["dedupKey"], unique = true), Index(value = ["timestamp"])]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val amount: Long,
    val merchant: String,
    val rawText: String,
    val source: String,          // SMS, KAKAO, PUSH, MANUAL
    val category: String,        // Category.name
    val included: Boolean = true,
    val canceled: Boolean = false,
    /** 공동(남편과 공유) 여부. false면 개인 지출(회사 점심 등) — 월간 공유 리포트에서 제외. */
    val shared: Boolean = true,
    /** 결제자: ME(내 카드) | HUSBAND(남편 카드). 자동 수집은 항상 ME. */
    val payer: String = PAYER_ME,
    val memo: String = "",
    val dedupKey: String
) {
    companion object {
        const val PAYER_ME = "ME"
        const val PAYER_HUSBAND = "HUSBAND"
    }
}
