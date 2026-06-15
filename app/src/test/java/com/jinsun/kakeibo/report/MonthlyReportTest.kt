package com.jinsun.kakeibo.report

import com.jinsun.kakeibo.data.model.Category
import com.jinsun.kakeibo.data.model.TransactionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class MonthlyReportTest {

    private fun tx(
        amount: Long,
        merchant: String,
        category: Category,
        included: Boolean = true,
        canceled: Boolean = false,
        shared: Boolean = true,
        payer: String = TransactionEntity.PAYER_ME,
        rawText: String = "비밀 원문 $merchant"
    ) = TransactionEntity(
        id = amount,
        timestamp = 1_750_000_000_000L,
        amount = amount,
        merchant = merchant,
        rawText = rawText,
        source = "SMS",
        category = category.name,
        included = included,
        canceled = canceled,
        shared = shared,
        payer = payer,
        dedupKey = "$amount-$merchant"
    )

    @Test
    fun `개인 표시 내역은 카테고리와 무관하게 제외`() {
        val report = MonthlyReport.from(
            YearMonth.of(2026, 5),
            listOf(
                tx(10000, "쿠팡이츠", Category.FOOD),
                tx(20000, "다이소", Category.LIVING),
                tx(99000, "개인용 결제", Category.OTHER, shared = false)
            )
        )
        assertEquals(10000L, report.foodTotal)
        assertEquals(20000L, report.livingTotal)
        assertEquals(0L, report.otherTotal)
        assertEquals(30000L, report.total)
        val text = ReportFormatter.toText(report)
        assertFalse("개인 내역이 공유 텍스트에 노출되면 안 됨", text.contains("개인용 결제"))
    }

    @Test
    fun `기타라도 공동이면 리포트에 포함`() {
        val report = MonthlyReport.from(
            YearMonth.of(2026, 5),
            listOf(
                tx(10000, "쿠팡이츠", Category.FOOD),
                tx(15000, "공동 선물", Category.OTHER, shared = true)
            )
        )
        assertEquals(15000L, report.otherTotal)
        assertEquals(25000L, report.total)
        val text = ReportFormatter.toText(report)
        assertTrue(text.contains("[기타]"))
        assertTrue(text.contains("공동 선물"))
    }

    @Test
    fun `제외하거나 취소된 내역은 공유되지 않음`() {
        val report = MonthlyReport.from(
            YearMonth.of(2026, 5),
            listOf(
                tx(10000, "쿠팡이츠", Category.FOOD),
                tx(50000, "쿠팡 선물", Category.FOOD, included = false),
                tx(30000, "취소된 쿠팡", Category.FOOD, canceled = true)
            )
        )
        assertEquals(10000L, report.foodTotal)
        val text = ReportFormatter.toText(report)
        assertFalse(text.contains("쿠팡 선물"))
        assertFalse(text.contains("취소된 쿠팡"))
    }

    @Test
    fun `수신 원문은 어떤 경우에도 텍스트에 포함되지 않음`() {
        val report = MonthlyReport.from(
            YearMonth.of(2026, 5),
            listOf(tx(10000, "쿠팡이츠", Category.FOOD))
        )
        val text = ReportFormatter.toText(report)
        assertFalse(text.contains("비밀 원문"))
        assertTrue(text.contains("쿠팡이츠"))
        assertTrue(text.contains("10,000원"))
    }

    @Test
    fun `개인 지출은 식비여도 공유되지 않음`() {
        val report = MonthlyReport.from(
            YearMonth.of(2026, 5),
            listOf(
                tx(8000, "회사앞 김치찌개", Category.FOOD, shared = false),
                tx(45000, "주말 외식", Category.FOOD, shared = true)
            )
        )
        assertEquals(45000L, report.foodTotal)
        val text = ReportFormatter.toText(report)
        assertFalse("개인(회사) 식비가 공유되면 안 됨", text.contains("회사앞 김치찌개"))
        assertTrue(text.contains("주말 외식"))
    }

    @Test
    fun `옥수 카드 결제는 옥수 표기가 붙음`() {
        val report = MonthlyReport.from(
            YearMonth.of(2026, 5),
            listOf(
                tx(45000, "주말 외식", Category.FOOD, payer = TransactionEntity.PAYER_HUSBAND)
            )
        )
        val text = ReportFormatter.toText(report)
        assertTrue(text.contains("주말 외식 (옥수)"))
    }

    @Test
    fun `빈 리포트 판정 - 개인 내역만 있으면 빈 리포트`() {
        val report = MonthlyReport.from(
            YearMonth.of(2026, 5),
            listOf(tx(99000, "개인용 결제", Category.OTHER, shared = false))
        )
        assertTrue(report.isEmpty)
    }
}
