package com.jinsun.kakeibo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 고정지출 — 월세·관리비·구독처럼 알림 없이 매달 나가는 공동 지출.
 * 매달 [dayOfMonth]일에 자동으로 내역에 기록된다 (한 달에 한 번, 멱등).
 */
@Entity(tableName = "recurring")
data class RecurringEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Long,
    val category: String,            // Category.name
    val dayOfMonth: Int,             // 1..28
    val shared: Boolean = true,
    val payer: String = TransactionEntity.PAYER_ME
)
