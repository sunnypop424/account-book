package com.jinsun.kakeibo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 키워드 → 카테고리 자동 분류 규칙.
 * 키워드가 가맹점명 또는 원문 메시지에 포함되면 해당 카테고리로 분류된다.
 * priority가 높을수록 먼저 평가된다(긴 키워드를 높게: 쿠팡이츠 > 쿠팡).
 */
@Entity(tableName = "rules")
data class RuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val keyword: String,
    val category: String,        // Category.name
    val priority: Int = 0
)
