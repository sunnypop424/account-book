package com.jinsun.kakeibo.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentParserTest {

    @Test
    fun `신한카드 승인 문자`() {
        val text = """
            [Web발신]
            신한카드승인 진*선
            12,340원(일시불)
            06/12 13:45 쿠팡
            누적1,234,567원
        """.trimIndent()
        val p = PaymentParser.parse(text)
        assertNotNull(p)
        assertEquals(12340L, p!!.amount)
        assertEquals("쿠팡", p.merchant)
        assertEquals(false, p.isCancel)
    }

    @Test
    fun `한 줄 승인 문자`() {
        val text = "[Web발신] KB국민카드 승인 진*선 45,000원 일시불 06/12 19:02 쿠팡이츠 누적345,000원"
        val p = PaymentParser.parse(text)
        assertNotNull(p)
        assertEquals(45000L, p!!.amount)
        assertEquals("쿠팡이츠", p.merchant)
    }

    @Test
    fun `카카오페이 형식 - 가맹점이 금액 앞`() {
        val text = "쿠팡이츠 23,500원 결제 완료"
        val p = PaymentParser.parse(text)
        assertNotNull(p)
        assertEquals(23500L, p!!.amount)
        assertEquals("쿠팡이츠", p.merchant)
    }

    @Test
    fun `승인취소 감지`() {
        val text = "[Web발신] 신한카드승인취소 진*선 12,340원 06/12 14:00 쿠팡"
        val p = PaymentParser.parse(text)
        assertNotNull(p)
        assertTrue(p!!.isCancel)
    }

    @Test
    fun `광고 문자는 무시`() {
        val text = "(광고) 지금 결제하면 10,000원 할인! 무료수신거부 080-000-0000"
        assertNull(PaymentParser.parse(text))
    }

    @Test
    fun `입금 알림은 무시`() {
        val text = "[Web발신] 신한은행 입금 500,000원 급여"
        assertNull(PaymentParser.parse(text))
    }

    @Test
    fun `금액 없는 메시지는 무시`() {
        assertNull(PaymentParser.parse("오늘 저녁에 뭐 먹을까?"))
    }

    @Test
    fun `같은 결제는 채널이 달라도 같은 dedupKey`() {
        val t = 1_700_000_000_000L
        val k1 = PaymentParser.dedupKey(12340, "쿠팡", t)
        val k2 = PaymentParser.dedupKey(12340, "쿠팡 ", t + 30_000) // 30초 뒤 카톡 알림
        assertEquals(k1, k2)
    }

    @Test
    fun `다른 금액은 다른 dedupKey`() {
        val t = 1_700_000_000_000L
        val k1 = PaymentParser.dedupKey(12340, "쿠팡", t)
        val k2 = PaymentParser.dedupKey(9900, "쿠팡", t)
        assertTrue(k1 != k2)
    }
}
