package com.jinsun.kakeibo.report

import com.jinsun.kakeibo.data.MerchantGrouping
import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.data.model.TransactionEntity
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 옥수(남편)와 공유하는 월간 리포트.
 *
 * 프라이버시 규칙: **공동(shared)으로 표시되고 합계에 포함된 내역만** 들어간다
 * (식비·생활비·기타 모두 — 기타라도 공동이면 공유). 개인 지출(회사 점심 등),
 * 합계에서 제외한 내역, 취소된 내역, 수신 원문(rawText)은 어떤 형식
 * (텍스트/이미지)으로도 공유 대상에 포함되지 않는다.
 *
 * 표기: 결제자가 옥수면 사용처 뒤에 "(옥수)"를 붙인다.
 */
data class ReportItem(
    val timestamp: Long,
    val merchant: String,
    val amount: Long
)

/** 사용처 TOP — 통계와 동일한 키워드 그룹핑("쿠팡이츠 치킨" → 쿠팡이츠) 적용 */
data class TopMerchant(
    val name: String,
    val count: Int,
    val amount: Long
)

data class MonthlyReport(
    val month: YearMonth,
    val foodItems: List<ReportItem>,
    val livingItems: List<ReportItem>,
    val otherItems: List<ReportItem> = emptyList(),
    val topMerchants: List<TopMerchant> = emptyList()
) {
    val foodTotal: Long get() = foodItems.sumOf { it.amount }
    val livingTotal: Long get() = livingItems.sumOf { it.amount }
    val otherTotal: Long get() = otherItems.sumOf { it.amount }
    val total: Long get() = foodTotal + livingTotal + otherTotal
    val isEmpty: Boolean
        get() = foodItems.isEmpty() && livingItems.isEmpty() && otherItems.isEmpty()

    companion object {
        fun from(
            month: YearMonth,
            transactions: List<TransactionEntity>,
            ruleKeywords: List<String> = emptyList()
        ): MonthlyReport {
            val sharedOnly = transactions.filter {
                it.shared && it.included && !it.canceled
            }
            fun label(tx: TransactionEntity) =
                if (tx.payer == TransactionEntity.PAYER_HUSBAND) "${tx.merchant} (옥수)" else tx.merchant
            fun items(category: Category) = sharedOnly
                .filter { it.category == category.name }
                .sortedBy { it.timestamp }
                .map { ReportItem(it.timestamp, label(it), it.amount) }
            val top = sharedOnly
                .groupBy { MerchantGrouping.canonical(it.merchant, ruleKeywords) }
                .map { (name, txs) -> TopMerchant(name, txs.size, txs.sumOf { it.amount }) }
                .sortedByDescending { it.amount }
                .take(5)
            return MonthlyReport(
                month,
                items(Category.FOOD),
                items(Category.LIVING),
                items(Category.OTHER),
                top
            )
        }
    }
}

object ReportFormatter {
    private val DAY = DateTimeFormatter.ofPattern("M/d")

    fun won(amount: Long): String = "%,d원".format(amount)

    private fun ReportItem.dayText(): String =
        Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate().format(DAY)

    fun toText(report: MonthlyReport): String = buildString {
        appendLine("${report.month.year}년 ${report.month.monthValue}월 가계부")
        appendLine()
        appendLine("식비 ${won(report.foodTotal)}")
        appendLine("생활비 ${won(report.livingTotal)}")
        if (report.otherItems.isNotEmpty()) {
            appendLine("기타 ${won(report.otherTotal)}")
        }
        appendLine("합계 ${won(report.total)}")
        fun section(name: String, items: List<ReportItem>) {
            if (items.isEmpty()) return
            appendLine()
            appendLine("[$name]")
            items.forEach {
                appendLine("${it.dayText()} ${it.merchant} ${won(it.amount)}")
            }
        }
        section("식비", report.foodItems)
        section("생활비", report.livingItems)
        section("기타", report.otherItems)
    }.trimEnd()
}
