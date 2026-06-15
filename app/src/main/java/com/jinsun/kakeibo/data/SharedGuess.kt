package com.jinsun.kakeibo.data

import com.jinsun.kakeibo.data.model.Category
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId

/**
 * 자동 수집된 결제의 공동/개인 기본값 추측.
 * 어디까지나 기본값이며, 내역 행에서 한 번의 탭으로 뒤집을 수 있다.
 *
 *  - 식비: 배달앱이면 공동(집 배달), 평일 점심(11~14시)이면 개인(회사 점심), 그 외 공동
 *  - 생활비: 공동
 *  - 기타: 개인 (리포트에 어차피 안 들어가지만, 안전한 기본값)
 */
object SharedGuess {

    private val DELIVERY_KEYWORDS = listOf("쿠팡이츠", "배달의민족", "배민", "요기요", "배달")

    fun guess(
        category: Category,
        merchant: String,
        rawText: String,
        timestamp: Long,
        zone: ZoneId = ZoneId.systemDefault()
    ): Boolean = when (category) {
        Category.LIVING -> true
        Category.OTHER -> false
        Category.FOOD -> {
            val text = "$merchant $rawText"
            if (DELIVERY_KEYWORDS.any { text.contains(it) }) {
                true
            } else {
                val dt = Instant.ofEpochMilli(timestamp).atZone(zone)
                val weekday = dt.dayOfWeek != DayOfWeek.SATURDAY && dt.dayOfWeek != DayOfWeek.SUNDAY
                val lunch = dt.hour in 11..13   // 11:00 ~ 13:59
                !(weekday && lunch)
            }
        }
    }
}
